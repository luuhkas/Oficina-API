package com.oficina.api.dto;

import jakarta.validation.constraints.*;

public record VeiculoRequest(

        @NotBlank(message = "Placa e obrigatoria")
        @Pattern(regexp = "[A-Z]{3}[0-9][A-Z0-9][0-9]{2}|[A-Z]{3}[0-9]{4}",
                message = "Placa invalida (formatos: ABC1234 ou ABC1D23)")
        String placa,

        @NotBlank(message = "Marca e obrigatoria")
        @Size(max = 60)
        String marca,

        @NotBlank(message = "Modelo e obrigatorio")
        @Size(max = 80)
        String modelo,

        @Min(1900) @Max(2100)
        Integer ano,

        @Size(max = 30)
        String cor,

        @PositiveOrZero
        Integer km,

        @NotNull(message = "Cliente e obrigatorio")
        Long clienteId
) {}
