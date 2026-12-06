package com.dev.codearena.dto.user;

import com.dev.codearena.models.enums.UserRole;

import java.time.Instant;

public record UserResponse(
        Long id,
        String name,
        String username,
        String email,
        UserRole role,
        Instant createdAt
) {
}
