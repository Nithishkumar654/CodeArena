package com.dev.codearenaapi.dto.problem;

import com.dev.codearenacommon.models.enums.Difficulty;

public record ProblemResponse(
        Long id,
        String slug,
        String title,
        String description,
        String constraints,
        String inputFormat,
        String outputFormat,
        String hints,
        Difficulty difficulty,
        Integer timeLimitMs,
        Integer memoryLimitMb
) {
}
