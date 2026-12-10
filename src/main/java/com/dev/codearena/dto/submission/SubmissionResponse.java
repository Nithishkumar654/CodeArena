package com.dev.codearena.dto.submission;

import com.dev.codearena.models.enums.Language;
import com.dev.codearena.models.enums.SubmissionStatus;
import com.dev.codearena.models.enums.Verdict;

import java.time.Instant;

public record SubmissionResponse(
        Long id,
        Long userId,
        Long problemId,
        String sourceCode,
        Language language,
        SubmissionStatus status,
        Verdict verdict,
        Integer passedTestCases,
        Integer totalTestCases,
        Long maxExecutionTimeMs,
        Long peakMemoryUsageBytes,
        String compilationOutput,
        Instant startedAt,
        Instant completedAt,
        String failureReason
) {
}
