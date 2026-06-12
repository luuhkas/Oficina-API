package com.oficina.api.dto;

import jakarta.validation.constraints.Size;

public record AtualizarOrdemServicoRequest(

        Long mecanicoResponsavelId,

        @Size(max = 1000)
        String observacao
) {}
