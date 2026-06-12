package com.oficina.api.dto;

import com.oficina.api.entity.Mecanico;

public record MecanicoResponse(
        Long id,
        String nome,
        String cpf,
        String especialidade,
        Boolean ativo,
        Long usuarioId,
        String usuarioEmail
) {
    public static MecanicoResponse from(Mecanico m) {
        if (m == null) return null;
        return new MecanicoResponse(
                m.getId(),
                m.getNome(),
                m.getCpf(),
                m.getEspecialidade(),
                m.getAtivo(),
                m.getUsuario() != null ? m.getUsuario().getId() : null,
                m.getUsuario() != null ? m.getUsuario().getEmail() : null
        );
    }
}
