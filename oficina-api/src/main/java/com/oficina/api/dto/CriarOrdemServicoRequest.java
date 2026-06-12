package com.oficina.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarOrdemServicoRequest(

        @NotNull(message = "Veiculo e obrigatorio")
        Long veiculoId,

        Long mecanicoResponsavelId,

        @Size(max = 1000)
        String observacao
) {}
