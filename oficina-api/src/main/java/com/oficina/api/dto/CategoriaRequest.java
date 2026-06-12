package com.oficina.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(

        @NotBlank(message = "Nome e obrigatorio")
        @Size(max = 80)
        String nome,

        @Size(max = 255)
        String descricao
) {}
