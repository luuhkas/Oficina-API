package com.oficina.api.dto;

import com.oficina.api.entity.Pagamento;
import com.oficina.api.enums.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id,
        FormaPagamento forma,
        BigDecimal valor,
        LocalDateTime pagoEm,
        String observacao
) {
    public static PagamentoResponse from(Pagamento p) {
        if (p == null) return null;
        return new PagamentoResponse(
                p.getId(),
                p.getForma(),
                p.getValor(),
                p.getPagoEm(),
                p.getObservacao()
        );
    }
}
