package com.oficina.api.dto;

import com.oficina.api.entity.Peca;

import java.math.BigDecimal;

public record PecaResponse(
        Long id,
        String nome,
        String codigo,
        BigDecimal precoVenda,
        Integer estoque,
        Long categoriaId,
        String categoriaNome,
        Long fornecedorId,
        String fornecedorRazaoSocial
) {
    public static PecaResponse from(Peca p) {
        if (p == null) return null;
        return new PecaResponse(
                p.getId(),
                p.getNome(),
                p.getCodigo(),
                p.getPrecoVenda(),
                p.getEstoque(),
                p.getCategoria() != null ? p.getCategoria().getId() : null,
                p.getCategoria() != null ? p.getCategoria().getNome() : null,
                p.getFornecedor() != null ? p.getFornecedor().getId() : null,
                p.getFornecedor() != null ? p.getFornecedor().getRazaoSocial() : null
        );
    }
}
