package com.dev.codearenaapi.mappers;

import com.dev.codearenaapi.dto.submission.SubmissionResponse;
import com.dev.codearenaapi.dto.submission.TestCaseResultResponse;
import com.dev.codearenacommon.dto.TestCaseResultView;
import com.dev.codearenacommon.models.Submission;

public final class SubmissionMapper {
    private SubmissionMapper() {
    }

    public static TestCaseResultResponse toTestCaseResultResponse(TestCaseResultView view) {
        return new TestCaseResultResponse(
                view.seqNumber(),
                view.isSample(),
                view.verdict(),
                view.input(),
                view.expectedOutput(),
                view.actualOutput()
        );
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
