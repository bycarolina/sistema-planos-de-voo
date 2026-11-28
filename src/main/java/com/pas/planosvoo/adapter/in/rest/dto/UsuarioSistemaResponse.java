package com.pas.planosvoo.adapter.in.rest.dto;

import com.pas.planosvoo.domain.model.UsuarioSistema;

public record UsuarioSistemaResponse(
        Long id,
        String username,
        String perfil
) {
    public static UsuarioSistemaResponse from(UsuarioSistema usuario) {
        return new UsuarioSistemaResponse(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getPerfil()
        );
    }
}
