package com.oficina.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequest(

        @NotBlank(message = "Nome e obrigatorio")
        @Size(max = 120)
        String nome,

        @NotBlank(message = "CPF/CNPJ e obrigatorio")
        @Pattern(regexp = "\\d{11}|\\d{14}", message = "CPF (11 digitos) ou CNPJ (14 digitos), apenas numeros")
        String cpfCnpj,

        @Size(max = 20)
        String telefone,

        @Email(message = "Email invalido")
        @Size(max = 150)
        String email,

        Long enderecoId
) {}
