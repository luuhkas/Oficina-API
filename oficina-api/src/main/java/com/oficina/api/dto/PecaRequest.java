package com.oficina.api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PecaRequest(

        @NotBlank(message = "Nome e obrigatorio")
        @Size(max = 120)
        String nome,

        @NotBlank(message = "Codigo e obrigatorio")
        @Size(max = 50)
        String codigo,

        @NotNull(message = "Preco e obrigatorio")
        @DecimalMin(value = "0.00", message = "Preco nao pode ser negativo")
        BigDecimal precoVenda,

        @NotNull @PositiveOrZero
        Integer estoque,

        @NotNull(message = "Categoria e obrigatoria")
        Long categoriaId,

        @NotNull(message = "Fornecedor e obrigatorio")
        Long fornecedorId
) {}
