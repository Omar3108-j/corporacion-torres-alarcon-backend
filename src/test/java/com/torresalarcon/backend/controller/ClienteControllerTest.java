package com.torresalarcon.backend.controller;

import com.torresalarcon.backend.entity.*;
import com.torresalarcon.backend.repository.*;
import com.torresalarcon.backend.security.JwtService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class ClienteControllerTest {
    @Autowired MockMvc mockMvc;
    @Autowired ClienteRepository clientes;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;
    private String adminToken, cotizadorToken;
    private static final String CLIENTE = """
            {"tipoDocumento":"RUC","numeroDocumento":"20123456789","razonSocial":"Cliente Prueba SAC",
            "nombreComercial":"Cliente Prueba","direccion":"Lima","telefono":"999111222",
            "correo":"cliente@example.com","contacto":"Contacto"}
            """;

    @BeforeEach void setUp() {
        clientes.deleteAll(); usuarios.deleteAll();
        Usuario admin = usuarios.save(usuario("clientes.admin", "clientes.admin@example.com", RolUsuario.ADMIN));
        Usuario cotizador = usuarios.save(usuario("clientes.cotizador", "clientes.cotizador@example.com", RolUsuario.COTIZADOR));
        adminToken = jwtService.generateToken(admin); cotizadorToken = jwtService.generateToken(cotizador);
    }

    @Test void crearCliente() throws Exception {
        mockMvc.perform(post("/api/clientes").header("Authorization", bearer(adminToken)).contentType(MediaType.APPLICATION_JSON).content(CLIENTE))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.razonSocial").value("Cliente Prueba SAC"))
                .andExpect(jsonPath("$.activo").value(true));
    }
    @Test void consultarYBuscarCliente() throws Exception {
        Cliente c = guardar("Cliente Torres", "20123456789");
        mockMvc.perform(get("/api/clientes/{id}", c.getId()).header("Authorization", bearer(cotizadorToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(c.getId()));
        mockMvc.perform(get("/api/clientes").param("buscar", "torres").header("Authorization", bearer(cotizadorToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].razonSocial").value("Cliente Torres"));
    }
    @Test void editarCliente() throws Exception {
        Cliente c = guardar("Anterior", null);
        mockMvc.perform(put("/api/clientes/{id}", c.getId()).header("Authorization", bearer(cotizadorToken))
                .contentType(MediaType.APPLICATION_JSON).content(CLIENTE.replace("Cliente Prueba SAC", "Cliente Editado SAC")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.razonSocial").value("Cliente Editado SAC"));
    }
    @Test void documentoDuplicado() throws Exception {
        guardar("Existente", "20123456789");
        mockMvc.perform(post("/api/clientes").header("Authorization", bearer(adminToken)).contentType(MediaType.APPLICATION_JSON).content(CLIENTE))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("Ya existe un cliente con ese número de documento"));
    }
    @Test void rucInvalido() throws Exception { validarDocumentoInvalido(CLIENTE.replace("20123456789", "123")); }
    @Test void dniInvalido() throws Exception { validarDocumentoInvalido(CLIENTE.replace("\"RUC\"", "\"DNI\"").replace("20123456789", "1234567")); }
    @Test void correoInvalido() throws Exception {
        mockMvc.perform(post("/api/clientes").header("Authorization", bearer(adminToken)).contentType(MediaType.APPLICATION_JSON)
                .content(CLIENTE.replace("cliente@example.com", "correo-invalido"))).andExpect(status().isBadRequest());
    }
    @Test void adminCambiaEstado() throws Exception {
        Cliente c = guardar("Estado", null);
        mockMvc.perform(patch("/api/clientes/{id}/estado", c.getId()).header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(false));
    }
    @Test void cotizadorPuedeCrear() throws Exception {
        mockMvc.perform(post("/api/clientes").header("Authorization", bearer(cotizadorToken)).contentType(MediaType.APPLICATION_JSON).content(CLIENTE))
                .andExpect(status().isCreated());
    }
    @Test void cotizadorNoPuedeCambiarEstado() throws Exception {
        Cliente c = guardar("Estado", null);
        mockMvc.perform(patch("/api/clientes/{id}/estado", c.getId()).header("Authorization", bearer(cotizadorToken))
                .contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}"))
                .andExpect(status().isForbidden());
    }
    @Test void accesoSinTokenRechazado() throws Exception { mockMvc.perform(get("/api/clientes")).andExpect(status().isUnauthorized()); }

    private void validarDocumentoInvalido(String json) throws Exception {
        mockMvc.perform(post("/api/clientes").header("Authorization", bearer(adminToken)).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }
    private Cliente guardar(String razonSocial, String documento) {
        return clientes.save(Cliente.builder().tipoDocumento(documento == null ? null : TipoDocumentoCliente.RUC)
                .numeroDocumento(documento).razonSocial(razonSocial).activo(true).build());
    }
    private Usuario usuario(String username, String email, RolUsuario rol) {
        return Usuario.builder().username(username).email(email).nombre("Usuario Test").password(encoder.encode("ClaveSegura123!"))
                .rol(rol).activo(true).build();
    }
    private String bearer(String token) { return "Bearer " + token; }
}
