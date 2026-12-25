package com.dev.codearenaapi.dto.auth;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Name is required")
        @Size (min = 2, max = 100, message = "Name must contain 2 to 100 characters")
        String name,
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 20,
                message = "Username must contain 3 to 20 characters")
        @Pattern(regexp = "^[a-z0-9_]+$",
                message = "Username can only contain lowercase letters, digits and underscores")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 255, message = "Email is too long")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 15, max = 72,
                message = "Password must contain 15 to 72 characters")
        String password
) {
}
