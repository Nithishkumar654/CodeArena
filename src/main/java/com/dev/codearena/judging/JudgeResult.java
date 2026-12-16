package com.dev.codearena.judging;

import com.dev.codearena.models.enums.Verdict;

public record JudgeResult(
        Verdict verdict,
        String actualOutput,
        String stderr,
        Long executionTimeMs,
        Long memoryUsageBytes,
        String compilationOutput
) {
}
