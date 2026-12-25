package com.dev.codearenaapi.mappers;

import com.dev.codearenaapi.dto.submission.SubmissionResponse;
import com.dev.codearenaapi.dto.submission.TestCaseResultResponse;
import com.dev.codearenacommon.models.Submission;
import com.dev.codearenacommon.models.TestCase;
import com.dev.codearenacommon.models.TestCaseResult;

public final class SubmissionMapper {
    private SubmissionMapper() {
    }

    public static TestCaseResultResponse toTestCaseResultResponse(TestCaseResult testCaseResult) {
        TestCase testCase = testCaseResult.getTestCase();
        boolean sample = Boolean.TRUE.equals(testCase.getIsSample());

        return new TestCaseResultResponse(
                testCase.getSeqNumber(),
                sample,
                testCaseResult.getVerdict(),
                sample ? testCase.getInput() : null,
                sample ? testCase.getExpectedOutput() : null,
                sample ? testCaseResult.getActualOutput() : null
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
