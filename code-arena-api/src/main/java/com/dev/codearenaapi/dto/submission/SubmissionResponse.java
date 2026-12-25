package com.dev.codearenaapi.dto.submission;

import com.dev.codearenacommon.models.enums.Language;
import com.dev.codearenacommon.models.enums.SubmissionStatus;
import com.dev.codearenacommon.models.enums.Verdict;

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
