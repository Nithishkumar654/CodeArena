package com.dev.codearenaapi.dto.problem;

import com.dev.codearenacommon.models.enums.Difficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateProblemRequest (
        @NotBlank
        String title,
        @NotBlank
        String description,
        @NotBlank
        String constraints,
        String inputFormat,
        String outputFormat,
        String hints,
        @NotNull Difficulty difficulty,
        @NotNull @Positive Integer timeLimitMs,
        @NotNull @Positive Integer memoryLimitMb
) {
}
