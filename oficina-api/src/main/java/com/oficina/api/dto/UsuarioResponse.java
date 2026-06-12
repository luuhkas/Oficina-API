package com.oficina.api.dto;

import com.oficina.api.entity.Usuario;
import com.oficina.api.enums.Role;

import java.time.LocalDateTime;

/**
 * Resposta de Usuario — NUNCA inclui senha_hash.
 */
public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        Role role,
        Boolean ativo,
        LocalDateTime criadoEm
) {
    public static UsuarioResponse from(Usuario u) {
        if (u == null) return null;
        return new UsuarioResponse(
                u.getId(),
                u.getNome(),
                u.getEmail(),
                u.getRole(),
                u.getAtivo(),
                u.getCriadoEm()
        );
    }
}
