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
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class ConfiguracionEmpresaControllerTest {
    @Autowired MockMvc mockMvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired ConfiguracionEmpresaRepository configuraciones;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;
    private String adminToken;
    private String cotizadorToken;
    private static final String VALID_REQUEST = """
            {"razonSocial":"Empresa Test","nombreComercial":"Test","ruc":"20123456789",
            "direccion":"Dirección Test","telefono":"123","whatsapp":"456","correo":"test@example.com",
            "bancoNombre":"BCP","cuentaSoles":"191-123","cciSoles":"002-191-123",
            "cuentaDolares":"191-456","cciDolares":"002-191-456",
            "logoUrl":"/logo.png","monedaPredeterminada":"PEN","igvPorcentaje":18.00,"validezCotizacionDias":7}
            """;

    @BeforeEach void setUp() {
        usuarios.deleteAll();
        Usuario admin = usuarios.save(usuario("config.admin", "config.admin@example.com", RolUsuario.ADMIN));
        Usuario cotizador = usuarios.save(usuario("config.cotizador", "config.cotizador@example.com", RolUsuario.COTIZADOR));
        adminToken = jwtService.generateToken(admin); cotizadorToken = jwtService.generateToken(cotizador);
        configuraciones.deleteAll();
        configuraciones.save(ConfiguracionEmpresa.builder().id(1L).monedaPredeterminada("PEN")
                .igvPorcentaje(new BigDecimal("18.00")).validezCotizacionDias(7).build());
    }

    @Test void getConfiguracionAutenticado() throws Exception {
        mockMvc.perform(get("/api/configuracion-empresa").header("Authorization", bearer(cotizadorToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1)).andExpect(jsonPath("$.monedaPredeterminada").value("PEN"));
    }
    @Test void putComoAdmin() throws Exception {
        mockMvc.perform(put("/api/configuracion-empresa").header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isOk()).andExpect(jsonPath("$.razonSocial").value("Empresa Test"))
                .andExpect(jsonPath("$.bancoNombre").value("BCP"))
                .andExpect(jsonPath("$.cciDolares").value("002-191-456"));
    }
    @Test void putComoCotizadorEsRechazado() throws Exception {
        mockMvc.perform(put("/api/configuracion-empresa").header("Authorization", bearer(cotizadorToken))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST)).andExpect(status().isForbidden());
    }
    @Test void getSinTokenEsRechazado() throws Exception {
        mockMvc.perform(get("/api/configuracion-empresa")).andExpect(status().isUnauthorized());
    }
    @Test void igvNegativoEsInvalido() throws Exception {
        mockMvc.perform(put("/api/configuracion-empresa").header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST.replace("18.00", "-1.00"))).andExpect(status().isBadRequest());
    }
    @Test void monedaInvalidaEsRechazada() throws Exception {
        mockMvc.perform(put("/api/configuracion-empresa").header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST.replace("\"PEN\"", "\"EUR\""))).andExpect(status().isBadRequest());
    }
    @Test void rucInvalidoDevuelveMensajeClaro() throws Exception {
        mockMvc.perform(put("/api/configuracion-empresa").header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST.replace("20123456789", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El RUC debe contener 11 dígitos"));
    }

    private Usuario usuario(String username, String email, RolUsuario rol) {
        return Usuario.builder().username(username).email(email).nombre("Usuario Test").password(encoder.encode("ClaveSegura123!"))
                .rol(rol).activo(true).build();
    }
    private String bearer(String token) { return "Bearer " + token; }
}
