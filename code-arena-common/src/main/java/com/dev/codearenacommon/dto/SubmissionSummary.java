package com.dev.codearenacommon.dto;

import com.dev.codearenacommon.models.enums.Language;
import com.dev.codearenacommon.models.enums.SubmissionStatus;
import com.dev.codearenacommon.models.enums.Verdict;

public record SubmissionSummary(
        Long id,
        String title,
        Language language,
        SubmissionStatus status,
        Verdict verdict,
        Long maxExecutionTimeMs
) {
}
