package com.oficina.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoRequest(

        @NotBlank(message = "Logradouro e obrigatorio")
        @Size(max = 150)
        String logradouro,

        @NotBlank(message = "Numero e obrigatorio")
        @Size(max = 20)
        String numero,

        @Size(max = 60)
        String complemento,

        @NotBlank(message = "Bairro e obrigatorio")
        @Size(max = 80)
        String bairro,

        @NotBlank(message = "Cidade e obrigatoria")
        @Size(max = 80)
        String cidade,

        @NotBlank(message = "UF e obrigatoria")
        @Size(min = 2, max = 2, message = "UF deve ter exatamente 2 caracteres")
        String uf,

        @Pattern(regexp = "\\d{8}|\\d{5}-?\\d{3}|", message = "CEP invalido (use 00000000 ou 00000-000)")
        String cep
) {}
