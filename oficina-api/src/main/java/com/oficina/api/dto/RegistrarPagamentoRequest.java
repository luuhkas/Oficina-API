package com.oficina.api.dto;

import com.oficina.api.enums.FormaPagamento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RegistrarPagamentoRequest(

        @NotNull(message = "Forma de pagamento e obrigatoria")
        FormaPagamento forma,

        @NotNull(message = "Valor e obrigatorio")
        @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
        BigDecimal valor,

        LocalDateTime pagoEm,

        @Size(max = 255)
        String observacao
) {}
