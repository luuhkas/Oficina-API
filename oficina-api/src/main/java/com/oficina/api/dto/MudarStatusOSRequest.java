package com.oficina.api.dto;

import com.oficina.api.enums.StatusOS;
import jakarta.validation.constraints.NotNull;

public record MudarStatusOSRequest(

        @NotNull(message = "Status e obrigatorio")
        StatusOS status
) {}
