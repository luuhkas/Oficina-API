package com.oficina.api.dto;

import com.oficina.api.entity.ItemOS;
import com.oficina.api.enums.TipoItem;

import java.math.BigDecimal;

public record ItemOSResponse(
        Long id,
        TipoItem tipo,
        Long pecaId,
        String pecaNome,
        Long servicoId,
        String servicoNome,
        Integer quantidade,
        BigDecimal valorUnitario,
        BigDecimal valorTotal
) {
    public static ItemOSResponse from(ItemOS i) {
        if (i == null) return null;
        return new ItemOSResponse(
                i.getId(),
                i.getTipo(),
                i.getPeca() != null ? i.getPeca().getId() : null,
                i.getPeca() != null ? i.getPeca().getNome() : null,
                i.getServico() != null ? i.getServico().getId() : null,
                i.getServico() != null ? i.getServico().getNome() : null,
                i.getQuantidade(),
                i.getValorUnitario(),
                i.getValorTotal()
        );
    }
}
