package com.dev.codearenaworker.judging;

import com.dev.codearenacommon.models.enums.Verdict;

public record JudgeResult(
        Verdict verdict,
        String actualOutput,
        String stderr,
        Long executionTimeMs,
        Long memoryUsageBytes,
        String compilationOutput
) {
}
