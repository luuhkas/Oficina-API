package com.oficina.api.dto;

import com.oficina.api.enums.TipoItem;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AdicionarItemOSRequest(

        @NotNull(message = "Tipo do item e obrigatorio (PECA ou SERVICO)")
        TipoItem tipo,

        Long pecaId,

        Long servicoId,

        @NotNull(message = "Quantidade e obrigatoria")
        @Positive(message = "Quantidade deve ser positiva")
        Integer quantidade
) {}
