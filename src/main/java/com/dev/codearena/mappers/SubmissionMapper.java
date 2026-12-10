package com.dev.codearena.mappers;

import com.dev.codearena.dto.submission.SubmissionResponse;
import com.dev.codearena.models.Submission;

public final class SubmissionMapper {
    private SubmissionMapper() {
    }

    public static SubmissionResponse toSubmissionResponse(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getUser().getId(),
                submission.getProblem().getId(),
                submission.getSourceCode(),
                submission.getLanguage(),
                submission.getStatus(),
                submission.getVerdict(),
                submission.getPassedTestCases(),
                submission.getTotalTestCases(),
                submission.getMaxExecutionTimeMs(),
                submission.getPeakMemoryUsageBytes(),
                submission.getCompilationOutput(),
                submission.getStartedAt(),
                submission.getCompletedAt(),
                submission.getFailureReason()
        );
    }
}
