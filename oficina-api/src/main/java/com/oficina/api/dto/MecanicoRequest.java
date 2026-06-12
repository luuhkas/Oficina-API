package com.oficina.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MecanicoRequest(

        @NotBlank(message = "Nome e obrigatorio")
        @Size(max = 120)
        String nome,

        @Pattern(regexp = "\\d{11}|", message = "CPF deve conter 11 digitos")
        String cpf,

        @Size(max = 80)
        String especialidade,

        Boolean ativo,

        Long usuarioId
) {}
