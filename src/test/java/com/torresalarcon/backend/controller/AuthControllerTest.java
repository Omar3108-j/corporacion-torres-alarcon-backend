package com.torresalarcon.backend.controller;

import com.torresalarcon.backend.entity.*;
import com.torresalarcon.backend.repository.UsuarioRepository;
import com.torresalarcon.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {
    @Autowired MockMvc mockMvc;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;
    private Usuario admin;

    @BeforeEach
    void setUp() {
        usuarioRepository.deleteAll();
        admin = usuarioRepository.save(Usuario.builder().username("admin.test").password(passwordEncoder.encode("ClaveSegura123!"))
                .nombre("Admin Test").email("admin.test@example.com").rol(RolUsuario.ADMIN).activo(true).build());
        usuarioRepository.save(Usuario.builder().username("inactivo.test").password(passwordEncoder.encode("ClaveSegura123!"))
                .nombre("Inactivo Test").email("inactivo.test@example.com").rol(RolUsuario.COTIZADOR).activo(false).build());
    }

    @Test void loginCorrecto() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin.test\",\"password\":\"ClaveSegura123!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.username").value("admin.test"))
                .andExpect(jsonPath("$.usuario.password").doesNotExist());
    }

    @Test void loginIncorrecto() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin.test\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("Usuario o contraseña incorrectos"));
    }

    @Test void usuarioInactivo() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"inactivo.test\",\"password\":\"ClaveSegura123!\"}"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.message").value("Usuario inactivo. Contacte al administrador."));
    }

    @Test void endpointProtegidoSinToken() throws Exception {
        mockMvc.perform(get("/api/dashboard/ventas-mensuales")).andExpect(status().isUnauthorized());
    }

    @Test void endpointProtegidoConTokenValido() throws Exception {
        mockMvc.perform(get("/api/dashboard/ventas-mensuales").header("Authorization", "Bearer " + jwtService.generateToken(admin)))
                .andExpect(status().isOk());
    }

    @Test void usuarioActual() throws Exception {
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + jwtService.generateToken(admin)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(admin.getId()))
                .andExpect(jsonPath("$.username").value("admin.test")).andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }
}
