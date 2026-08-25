package com.torresalarcon.backend.service;

import com.torresalarcon.backend.dto.*;
import com.torresalarcon.backend.entity.Usuario;
import com.torresalarcon.backend.repository.UsuarioRepository;
import com.torresalarcon.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public LoginResponse login(String username, String password) {
        Usuario usuario = usuarioRepository.findByUsernameIgnoreCase(username.trim()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));
        if (!usuario.isActivo()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuario inactivo. Contacte al administrador.");
        if (!passwordEncoder.matches(password, usuario.getPassword())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");
        return new LoginResponse(jwtService.generateToken(usuario), jwtService.getExpirationSeconds(), UsuarioResponse.from(usuario));
    }
    public UsuarioResponse currentUser(String username) {
        return usuarioRepository.findByUsernameIgnoreCase(username).map(UsuarioResponse::from).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
