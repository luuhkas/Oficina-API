package com.oficina.api.dto;

import com.oficina.api.enums.Role;

public record LoginResponse(
        String token,
        String email,
        Role role,
        long expiraEmMs
) {}
