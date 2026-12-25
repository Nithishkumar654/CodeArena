package com.dev.codearenaapi.dto.auth;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}
