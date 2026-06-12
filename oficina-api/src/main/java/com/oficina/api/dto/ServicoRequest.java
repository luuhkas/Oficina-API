package com.oficina.api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ServicoRequest(

        @NotBlank(message = "Nome e obrigatorio")
        @Size(max = 120)
        String nome,

        @Size(max = 500)
        String descricao,

        @NotNull(message = "Preco base e obrigatorio")
        @DecimalMin(value = "0.00", message = "Preco nao pode ser negativo")
        BigDecimal precoBase,

        @Positive(message = "Duracao deve ser positiva")
        Integer duracaoEstimadaMin,

        @NotNull(message = "Categoria e obrigatoria")
        Long categoriaId
) {}
