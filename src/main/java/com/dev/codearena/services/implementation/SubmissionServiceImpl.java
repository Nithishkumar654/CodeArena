package com.dev.codearena.services.implementation;

import com.dev.codearena.dto.submission.SubmissionResponse;
import com.dev.codearena.dto.submission.SubmissionResponseSlice;
import com.dev.codearena.exceptions.InvalidRequestException;
import com.dev.codearena.exceptions.ResourceNotFoundException;
import com.dev.codearena.judging.JudgeResult;
import com.dev.codearena.judging.JudgingService;
import com.dev.codearena.mappers.SubmissionMapper;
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
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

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

    @Override
    public Submission createSubmission(String username,
                                       String slug,
                                       String sourceCode,
                                       Language language) {
        User user = userService.findUserByUsername(username);
        Problem problem = problemService.findBySlug(slug);

        if (language != Language.PYTHON)
            throw new InvalidRequestException("Judger currently supports PYTHON only");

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
                                                   .build();
                testCaseResults.add(testCaseResult);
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

        return transactionTemplate.execute(status -> {
            int passed = (int) testCaseResults.stream()
                                              .filter(row -> row.getVerdict() == Verdict.ACCEPTED)
                                              .count();
            Verdict verdict = testCaseResults.stream()
                                             .map(TestCaseResult::getVerdict)
                                             .filter(verd -> verd != Verdict.ACCEPTED)
                                             .findFirst()
                                             .orElse(Verdict.ACCEPTED);
            testCaseResultRepository.saveAll(testCaseResults);
            saved.setVerdict(verdict);
            saved.setPassedTestCases(passed);
            saved.setStatus(SubmissionStatus.COMPLETED);
            saved.setCompletedAt(Instant.now());
            return submissionRepository.save(saved);
        });
    }

    @Override
    public SubmissionResponseSlice getAllSubmissions(String username,
                                                     Long cursorId,
                                                     Integer size) {

        Slice<Submission> submissions;
        Long userId = userService.findUserByUsername(username)
                                 .getId();
        if (cursorId == null) {
            submissions = submissionRepository.findByUser_IdOrderByIdDesc(userId,
                    PageRequest.of(0,
                            size));
        } else {
            submissions = submissionRepository.findByUser_IdAndIdLessThanOrderByIdDesc(userId,
                    cursorId,
                    PageRequest.of(0,
                            size));
        }
        List<Submission> submissionList = submissions.getContent();
        Long nextCursorId = (!submissionList.isEmpty() && submissions.hasNext() ? submissionList.getLast()
                                                                                                .getId() : null);
        List<SubmissionResponse> submissionResponses = new ArrayList<>();
        for (Submission submission : submissionList) {
            submissionResponses.add(SubmissionMapper.toSubmissionResponse(submission));
        }
        return new SubmissionResponseSlice(submissionResponses,
                nextCursorId,
                submissions.hasNext());
    }

    @Override
    public Submission getSubmissionByUser_UsernameAndId(String username,
                                                        Long id) {
        return submissionRepository.findSubmissionByUser_UsernameAndId(username,
                                           id)
                                   .orElseThrow(() -> new ResourceNotFoundException("Submission not found.."));
    }

    @Override
    public boolean existsById(Long id) {
        return submissionRepository.existsById(id);
    }
}
