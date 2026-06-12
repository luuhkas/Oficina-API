package com.oficina.api.dto;

import com.oficina.api.entity.Categoria;

public record CategoriaResponse(Long id, String nome, String descricao) {

    public static CategoriaResponse from(Categoria c) {
        if (c == null) return null;
        return new CategoriaResponse(c.getId(), c.getNome(), c.getDescricao());
    }
}
