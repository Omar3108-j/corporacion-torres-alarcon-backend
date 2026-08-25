package com.torresalarcon.backend.dto;

import com.torresalarcon.backend.entity.Usuario;

public record UsuarioResponse(Long id, String username, String nombre, String email, String rol) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getUsername(), usuario.getNombre(), usuario.getEmail(), usuario.getRol().name());
    }
}
