package com.dev.codearenaworker.judging;

import com.dev.codearenacommon.exceptions.ResourceNotFoundException;
import com.dev.codearenacommon.models.Submission;
import com.dev.codearenacommon.models.TestCase;
import com.dev.codearenacommon.models.TestCaseResult;
import com.dev.codearenacommon.models.enums.SubmissionStatus;
import com.dev.codearenacommon.models.enums.Verdict;
import com.dev.codearenacommon.repositories.SubmissionRepository;
import com.dev.codearenacommon.repositories.TestCaseRepository;
import com.dev.codearenacommon.repositories.TestCaseResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SubmissionJudgeExecutor {

    private final SubmissionRepository submissionRepository;
    private final TestCaseRepository testCaseRepository;
    private final TestCaseResultRepository testCaseResultRepository;
    private final JudgingService judgingService;
    private final TransactionTemplate template;

    public void judge(Long submissionId) {
        Submission submission = submissionRepository.findByIdWithProblem(submissionId)
                                                    .orElseThrow(() -> new ResourceNotFoundException(
                                                            "Submission not found: " + submissionId));
        if (submission.getStatus() == SubmissionStatus.COMPLETED) {
            return;
        }

        List<TestCase> testCases = testCaseRepository.findByProblem_IdOrderBySeqNumberAsc(
                submission.getProblem()
                          .getId());
        List<TestCaseResult> results = new ArrayList<>();
        String compilationOutput = null;

        for (TestCase testCase : testCases) {
            JudgeResult result = judgingService.judgeTestCase(submission,
                    testCase);
            results.add(TestCaseResult.builder()
                                      .testCase(testCase)
                                      .verdict(result.verdict())
                                      .actualOutput(result.actualOutput())
                                      .stderr(result.stderr())
                                      .executionTimeMs(result.executionTimeMs())
                                      .memoryUsageBytes(result.memoryUsageBytes())
                                      .build());

            if (result.verdict() != Verdict.ACCEPTED) {
                if (result.verdict() == Verdict.COMPILATION_ERROR) {
                    compilationOutput = result.compilationOutput();
                }
                break;
            }
        }

        String finalCompilationOutput = compilationOutput;
        template.executeWithoutResult(tx -> {
            Submission managed = submissionRepository.findByIdForUpdate(submissionId)
                                                     .orElseThrow(() -> new ResourceNotFoundException(
                                                             "Submission not found: " + submissionId));
            if (managed.getStatus() == SubmissionStatus.COMPLETED) {
                return;
            }

            for (TestCaseResult row : results) {
                row.setSubmission(managed);
            }
            testCaseResultRepository.saveAll(results);

            int passed = (int) results.stream()
                                      .filter(r -> r.getVerdict() == Verdict.ACCEPTED)
                                      .count();
            Verdict overallVerdict = results.stream()
                                            .map(TestCaseResult::getVerdict)
                                            .filter(v -> v != Verdict.ACCEPTED)
                                            .findFirst()
                                            .orElse(Verdict.ACCEPTED);
            Long maxTimeMs = results.stream()
                                    .map(TestCaseResult::getExecutionTimeMs)
                                    .filter(Objects::nonNull)
                                    .max(Long::compareTo)
                                    .orElse(0L);
            Long peakMemoryBytes = results.stream()
                                          .map(TestCaseResult::getMemoryUsageBytes)
                                          .filter(Objects::nonNull)
                                          .max(Long::compareTo)
                                          .orElse(0L);

            if (managed.getStartedAt() == null) {
                managed.setStartedAt(Instant.now());
            }
            managed.setVerdict(overallVerdict);
            managed.setPassedTestCases(passed);
            managed.setMaxExecutionTimeMs(maxTimeMs);
            managed.setPeakMemoryUsageBytes(peakMemoryBytes);
            managed.setCompilationOutput(finalCompilationOutput);
            managed.setFailureReason(null);
            managed.setStatus(SubmissionStatus.COMPLETED);
            managed.setCompletedAt(Instant.now());
            submissionRepository.save(managed);
        });
    }

    public void markRunning(Long submissionId) {
        template.executeWithoutResult(tx -> {
            Submission managed = submissionRepository.findByIdForUpdate(submissionId)
                                                     .orElseThrow(() -> new ResourceNotFoundException("Submission not found: " + submissionId));
            if (managed.getStatus() == SubmissionStatus.COMPLETED) return;
            if (managed.getStartedAt() == null) managed.setStartedAt(Instant.now());
            managed.setStatus(SubmissionStatus.RUNNING);
            managed.setFailureReason(null);
        });
    }

    public void markRetryPending(Long submissionId, String reason) {
        template.executeWithoutResult(tx -> {
            submissionRepository.findByIdForUpdate(submissionId).ifPresent(managed -> {
                if (managed.getStatus() == SubmissionStatus.COMPLETED) return;
                managed.setStatus(SubmissionStatus.RETRY_PENDING);
                managed.setFailureReason(reason);
            });
        });
    }

    public void markFailed(Long submissionId, String reason) {
        template.executeWithoutResult(tx -> {
            submissionRepository.findByIdForUpdate(submissionId).ifPresent(managed -> {
                if (managed.getStatus() == SubmissionStatus.COMPLETED) return;
                Instant now = Instant.now();
                if (managed.getStartedAt() == null) managed.setStartedAt(now);
                managed.setStatus(SubmissionStatus.FAILED);
                managed.setFailureReason(reason);
                managed.setCompletedAt(now);
            });
        });
    }
}
