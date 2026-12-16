package com.dev.codearena.services.implementation;

import com.dev.codearena.dto.SubmissionSummary;
import com.dev.codearena.dto.submission.SubmissionSummarySlice;
import com.dev.codearena.exceptions.InvalidRequestException;
import com.dev.codearena.exceptions.ResourceNotFoundException;
import com.dev.codearena.judging.JudgeResult;
import com.dev.codearena.judging.JudgingService;
import com.dev.codearena.judging.LanguageRegistry;
import com.dev.codearena.models.*;
import com.dev.codearena.models.enums.Language;
import com.dev.codearena.models.enums.SubmissionStatus;
import com.dev.codearena.models.enums.Verdict;
import com.dev.codearena.repositories.SubmissionRepository;
import com.dev.codearena.repositories.TestCaseRepository;
import com.dev.codearena.repositories.TestCaseResultRepository;
import com.dev.codearena.services.ProblemService;
import com.dev.codearena.services.SubmissionService;
import com.dev.codearena.services.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@AllArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final UserService userService;
    private final ProblemService problemService;
    private final SubmissionRepository submissionRepository;
    private final TestCaseRepository testCaseRepository;
    private final JudgingService judgingService;
    private final TestCaseResultRepository testCaseResultRepository;
    private final TransactionTemplate transactionTemplate;
    private final LanguageRegistry languageRegistry;

    @Override
    public Submission createSubmission(String username,
                                       String slug,
                                       String sourceCode,
                                       Language language) {
        User user = userService.findUserByUsername(username);
        Problem problem = problemService.findBySlug(slug);

        languageRegistry.getRequired(language);

        List<TestCase> testCases = testCaseRepository.findByProblem_IdOrderBySeqNumberAsc(problem.getId());

        if (testCases.isEmpty())
            throw new InvalidRequestException(
                    "This problem must have at least one test case for judging");

        Submission submission = Submission.builder()
                                          .user(user)
                                          .problem(problem)
                                          .sourceCode(sourceCode)
                                          .language(language)
                                          .status(SubmissionStatus.RUNNING)
                                          .startedAt(Instant.now())
                                          .totalTestCases(testCases.size())
                                          .build();

        Submission saved = submissionRepository.save(submission);
        List<TestCaseResult> testCaseResults = new ArrayList<>();
        String compilationOutput = null;

        try {
            for (var testCase : testCases) {
                JudgeResult result = judgingService.judgeTestCase(saved,
                        testCase);
                var testCaseResult = TestCaseResult.builder()
                                                   .submission(saved)
                                                   .testCase(testCase)
                                                   .verdict(result.verdict())
                                                   .actualOutput(result.actualOutput())
                                                   .stderr(result.stderr())
                                                   .executionTimeMs(result.executionTimeMs())
                                                   .memoryUsageBytes(result.memoryUsageBytes())
                                                   .build();
                testCaseResults.add(testCaseResult);

                if (result.verdict() == Verdict.COMPILATION_ERROR) {
                    compilationOutput =  result.compilationOutput();
                    break;
                }
                if (result.verdict() != Verdict.ACCEPTED) break;
            }
        } catch (RestClientException | IllegalStateException e) {
            log.warn("Piston execution failed for submission {} ({})",
                    saved.getId(),
                    e.getClass()
                     .getSimpleName());
            saved.setStatus(SubmissionStatus.FAILED);
//            throw new RuntimeException("Something went wrong.");
            saved.setFailureReason("Piston did not return execution result");
            saved.setCompletedAt(Instant.now());
            return submissionRepository.save(saved);
        }

        String finalCompilationOutput = compilationOutput;
        return transactionTemplate.execute(status -> {
            int passed = (int) testCaseResults.stream()
                                              .filter(row -> row.getVerdict() == Verdict.ACCEPTED)
                                              .count();
            Verdict verdict = testCaseResults.stream()
                                             .map(TestCaseResult::getVerdict)
                                             .filter(verd -> verd != Verdict.ACCEPTED)
                                             .findFirst()
                                             .orElse(Verdict.ACCEPTED);
            Long maxExecutionMs = testCaseResults.stream()
                                                 .map(TestCaseResult::getExecutionTimeMs)
                                                 .filter(Objects::nonNull)
                                                 .max(Long::compareTo)
                                                 .orElse(0L);
            Long peakMemoryBytes = testCaseResults.stream()
                                                  .map(TestCaseResult::getMemoryUsageBytes)
                                                  .filter(Objects::nonNull)
                                                  .max(Long::compareTo)
                                                  .orElse(0L);
            testCaseResultRepository.saveAll(testCaseResults);
            saved.setVerdict(verdict);
            saved.setPassedTestCases(passed);
            saved.setMaxExecutionTimeMs(maxExecutionMs);
            saved.setPeakMemoryUsageBytes(peakMemoryBytes);
            saved.setStatus(SubmissionStatus.COMPLETED);
            saved.setCompletedAt(Instant.now());
            return submissionRepository.save(saved);
        });
    }

    @Override
    public SubmissionSummarySlice getUserSubmissionSummaries(String username,
                                                             Long cursorId,
                                                             Integer size) {

        Long userId = userService.findUserByUsername(username)
                                 .getId();
        Pageable page = PaginationUtils.pageRequest(0,
                size);
        Slice<SubmissionSummary> submissions = (cursorId == null)
                ? submissionRepository.findUserSubmissionSummaries(userId,
                page)
                : submissionRepository.findUserSubmissionSummariesBefore(userId,
                cursorId,
                page);
        List<SubmissionSummary> submissionList = submissions.getContent();
        Long nextCursorId = (!submissionList.isEmpty() && submissions.hasNext() ? submissionList.getLast()
                                                                                                .id() : null);
        return new SubmissionSummarySlice(submissionList,
                nextCursorId,
                submissions.hasNext());
    }

    @Override
    public boolean existsById(Long id) {
        return submissionRepository.existsById(id);
    }

    @Override
    public Submission getSubmissionById(Long id) {
        return submissionRepository.findById(id)
                                   .orElseThrow(() -> new ResourceNotFoundException("Submission not found.."));
    }
}
