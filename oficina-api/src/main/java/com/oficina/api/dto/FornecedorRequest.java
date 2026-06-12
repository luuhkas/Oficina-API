package com.oficina.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FornecedorRequest(

        @NotBlank(message = "Razao social e obrigatoria")
        @Size(max = 150)
        String razaoSocial,

        @NotBlank(message = "CNPJ e obrigatorio")
        @Pattern(regexp = "\\d{14}", message = "CNPJ deve conter 14 digitos numericos")
        String cnpj,

        @Size(max = 20)
        String telefone,

        @Email(message = "Email invalido")
        @Size(max = 150)
        String email,

        Long enderecoId
) {}
