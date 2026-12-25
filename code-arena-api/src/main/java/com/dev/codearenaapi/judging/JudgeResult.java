package com.dev.codearenaapi.judging;

import com.dev.codearenaapi.models.enums.Verdict;

public record JudgeResult(
        Verdict verdict,
        String actualOutput,
        String stderr,
        Long executionTimeMs,
        Long memoryUsageBytes,
        String compilationOutput
) {
}
