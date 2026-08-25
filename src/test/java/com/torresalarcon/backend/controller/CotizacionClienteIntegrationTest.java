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

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class CotizacionClienteIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired CotizacionRepository cotizaciones;
    @Autowired ClienteRepository clientes;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;
    private String token;

    @BeforeEach void setUp() {
        cotizaciones.deleteAll(); clientes.deleteAll(); usuarios.deleteAll();
        Usuario user = usuarios.save(Usuario.builder().username("cotizacion.cliente").email("cotizacion.cliente@example.com")
                .nombre("Test").password(encoder.encode("ClaveSegura123!")).rol(RolUsuario.ADMIN).activo(true).build());
        token = jwtService.generateToken(user);
    }

    @Test void sinTokenNoPuedeConsultarCotizaciones() throws Exception {
        mockMvc.perform(get("/api/cotizaciones")).andExpect(status().isUnauthorized());
    }

    @Test void creaCotizacionConClienteYSnapshotCorrecto() throws Exception {
        Cliente c = cliente("Constructora ABC SAC", "20601234567", "999111222", true);
        crear(json(c.getId(), null, "IGNORADO", "000"));
        Cotizacion q = unica();
        assertEquals(c.getId(), q.getClienteId()); assertEquals("Constructora ABC SAC", q.getCliente());
        assertEquals("20601234567", q.getRuc()); assertEquals("999111222", q.getTelefono());
    }

    @Test void clienteInexistenteEsRechazado() throws Exception {
        crearEsperando(json(9999L, null, "Manual", "1"), status().isBadRequest());
    }

    @Test void clienteInactivoEsRechazado() throws Exception {
        Cliente c = cliente("Inactivo", "20111111111", "1", false);
        crearEsperando(json(c.getId(), null, "Manual", "1"), status().isBadRequest());
    }

    @Test void editarMaestroNoModificaSnapshot() throws Exception {
        Cliente c = cliente("Original", "20222222222", "111", true); crear(json(c.getId(), null, "", ""));
        c.setTelefono("NUEVO"); clientes.save(c);
        assertEquals("111", cotizaciones.findAll().get(0).getTelefono());
    }

    @Test void creaSinClienteId() throws Exception {
        crear(json(null, null, "Cliente Manual", "555"));
        Cotizacion q = unica(); assertNull(q.getClienteId()); assertEquals("Cliente Manual", q.getCliente());
    }

    @Test void editarSinCambiarClienteConservaSnapshot() throws Exception {
        Cliente c = cliente("Original", "20333333333", "111", true); crear(json(c.getId(), null, "", ""));
        Cotizacion q = unica();
        mockMvc.perform(put("/api/cotizaciones/{id}", q.getId()).header("Authorization", bearer()).contentType(MediaType.APPLICATION_JSON)
                .content(json(c.getId(), null, "ALTERADO", "999"))).andExpect(status().isOk());
        Cotizacion actual = cotizaciones.findById(q.getId()).orElseThrow();
        assertEquals("Original", actual.getCliente()); assertEquals("111", actual.getTelefono());
    }

    @Test void cambiarClienteActualizaSnapshot() throws Exception {
        Cliente primero = cliente("Primero", "20444444444", "111", true); crear(json(primero.getId(), null, "", ""));
        Cliente segundo = cliente("Segundo", "20555555555", "222", true); Cotizacion q = unica();
        mockMvc.perform(put("/api/cotizaciones/{id}", q.getId()).header("Authorization", bearer()).contentType(MediaType.APPLICATION_JSON)
                .content(json(segundo.getId(), null, "ALTERADO", "999"))).andExpect(status().isOk());
        Cotizacion actual = cotizaciones.findById(q.getId()).orElseThrow();
        assertEquals(segundo.getId(), actual.getClienteId()); assertEquals("Segundo", actual.getCliente()); assertEquals("222", actual.getTelefono());
    }

    @Test void cambiarAClienteInactivoEsRechazado() throws Exception {
        Cliente activo = cliente("Activo", "20444444445", "111", true); crear(json(activo.getId(), null, "", ""));
        Cliente inactivo = cliente("Inactivo", "20555555556", "222", false); Cotizacion q = unica();
        mockMvc.perform(put("/api/cotizaciones/{id}", q.getId()).header("Authorization", bearer()).contentType(MediaType.APPLICATION_JSON)
                .content(json(inactivo.getId(), null, "ALTERADO", "999"))).andExpect(status().isBadRequest());
        Cotizacion actual = cotizaciones.findById(q.getId()).orElseThrow();
        assertEquals(activo.getId(), actual.getClienteId()); assertEquals("Activo", actual.getCliente());
    }

    @Test void desvincularClienteConservaSnapshotManualEnviado() throws Exception {
        Cliente c = cliente("Registrado", "20555555557", "111", true); crear(json(c.getId(), null, "", ""));
        Cotizacion q = unica();
        mockMvc.perform(put("/api/cotizaciones/{id}", q.getId()).header("Authorization", bearer()).contentType(MediaType.APPLICATION_JSON)
                .content(json(null, null, "Snapshot manual", "777"))).andExpect(status().isOk());
        Cotizacion actual = cotizaciones.findById(q.getId()).orElseThrow();
        assertNull(actual.getClienteId()); assertEquals("Snapshot manual", actual.getCliente()); assertEquals("777", actual.getTelefono());
    }

    @Test void duplicarConservaClienteYSnapshotOriginal() throws Exception {
        Cliente c = cliente("Original", "20666666666", "111", true); crear(json(c.getId(), null, "", ""));
        Cotizacion origen = unica(); c.setTelefono("222"); clientes.save(c);
        crear(json(c.getId(), origen.getId(), "ALTERADO", "999"));
        Cotizacion duplicada = cotizaciones.findAll().stream().filter(q -> !q.getId().equals(origen.getId())).findFirst().orElseThrow();
        assertEquals(c.getId(), duplicada.getClienteId()); assertEquals("111", duplicada.getTelefono()); assertEquals("Original", duplicada.getCliente());
    }

    @Test void cotizacionHistoricaSinRelacionContinuaEditable() throws Exception {
        crear(json(null, null, "Histórico", "333")); Cotizacion q = unica();
        mockMvc.perform(put("/api/cotizaciones/{id}", q.getId()).header("Authorization", bearer()).contentType(MediaType.APPLICATION_JSON)
                .content(json(null, null, "Histórico editado", "444"))).andExpect(status().isOk());
        assertEquals("Histórico editado", cotizaciones.findById(q.getId()).orElseThrow().getCliente());
    }

    @Test void filtraPorClienteId() throws Exception {
        Cliente uno = cliente("Uno", "20777777777", "1", true); Cliente dos = cliente("Dos", "20888888888", "2", true);
        crear(json(uno.getId(), null, "", "")); crear(json(dos.getId(), null, "", ""));
        mockMvc.perform(get("/api/cotizaciones").param("clienteId", uno.getId().toString()).header("Authorization", bearer()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].clienteId").value(uno.getId())).andExpect(jsonPath("$[1]").doesNotExist());
    }

    private Cliente cliente(String nombre, String documento, String telefono, boolean activo) {
        return clientes.save(Cliente.builder().tipoDocumento(TipoDocumentoCliente.RUC).numeroDocumento(documento)
                .razonSocial(nombre).telefono(telefono).correo("cliente@example.com").direccion("Lima").activo(activo).build());
    }
    private String json(Long clienteId, Long origenId, String nombre, String telefono) {
        return "{\"clienteId\":" + (clienteId == null ? "null" : clienteId) + ",\"cotizacionOrigenId\":"
                + (origenId == null ? "null" : origenId) + ",\"cliente\":\"" + nombre + "\",\"telefono\":\"" + telefono
                + "\",\"moneda\":\"PEN\",\"detalles\":[]}";
    }
    private void crear(String json) throws Exception { crearEsperando(json, status().isOk()); }
    private void crearEsperando(String json, ResultMatcher statusMatcher) throws Exception {
        mockMvc.perform(post("/api/cotizaciones").header("Authorization", bearer()).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(statusMatcher);
    }
    private Cotizacion unica() { return cotizaciones.findAll().get(0); }
    private String bearer() { return "Bearer " + token; }
}
