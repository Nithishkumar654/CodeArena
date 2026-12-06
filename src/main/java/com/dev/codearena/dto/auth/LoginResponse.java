package com.dev.codearena.dto.auth;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}
