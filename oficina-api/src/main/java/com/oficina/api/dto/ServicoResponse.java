package com.oficina.api.dto;

import com.oficina.api.entity.Servico;

import java.math.BigDecimal;

public record ServicoResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal precoBase,
        Integer duracaoEstimadaMin,
        Long categoriaId,
        String categoriaNome
) {
    public static ServicoResponse from(Servico s) {
        if (s == null) return null;
        return new ServicoResponse(
                s.getId(),
                s.getNome(),
                s.getDescricao(),
                s.getPrecoBase(),
                s.getDuracaoEstimadaMin(),
                s.getCategoria() != null ? s.getCategoria().getId() : null,
                s.getCategoria() != null ? s.getCategoria().getNome() : null
        );
    }
}
