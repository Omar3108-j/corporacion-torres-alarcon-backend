package com.torresalarcon.backend.dto;

public record LoginResponse(String token, long expiresIn, UsuarioResponse usuario) {}
