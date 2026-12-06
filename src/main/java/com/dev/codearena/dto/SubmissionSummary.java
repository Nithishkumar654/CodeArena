package com.dev.codearena.dto;

import com.dev.codearena.models.enums.Language;
import com.dev.codearena.models.enums.Verdict;

public record SubmissionSummary(
        Long id,
        String title,
        Language language,
        Verdict verdict,
        Long maxExecutionTimeMs
) {
}
