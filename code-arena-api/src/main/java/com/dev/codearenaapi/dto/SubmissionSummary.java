package com.dev.codearenaapi.dto;

import com.dev.codearenaapi.models.enums.Language;
import com.dev.codearenaapi.models.enums.SubmissionStatus;
import com.dev.codearenaapi.models.enums.Verdict;

public record SubmissionSummary(
        Long id,
        String title,
        Language language,
        SubmissionStatus status,
        Verdict verdict,
        Long maxExecutionTimeMs
) {
}
