package com.dev.codearenaapi.dto.auth;


import com.dev.codearenacommon.models.enums.UserRole;

import java.time.Instant;

public record RegisterResponse(
        Long id,
        String name,
        String username,
        String email,
        UserRole role,
        Instant createdAt
) {
}
