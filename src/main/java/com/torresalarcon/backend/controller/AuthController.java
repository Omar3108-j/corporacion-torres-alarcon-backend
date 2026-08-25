package com.torresalarcon.backend.controller;

import com.torresalarcon.backend.dto.*;
import com.torresalarcon.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping("/login") public LoginResponse login(@Valid @RequestBody LoginRequest request) { return authService.login(request.username(), request.password()); }
    @GetMapping("/me") public UsuarioResponse me(Authentication authentication) { return authService.currentUser(authentication.getName()); }
}
