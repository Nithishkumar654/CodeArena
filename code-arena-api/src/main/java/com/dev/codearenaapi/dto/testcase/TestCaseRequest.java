package com.dev.codearenaapi.dto.testcase;

import jakarta.validation.constraints.NotNull;

public record TestCaseRequest(
        @NotNull String input,
        @NotNull String expectedOutput,
        @NotNull Boolean isSample,
        String explanation
) {
}
