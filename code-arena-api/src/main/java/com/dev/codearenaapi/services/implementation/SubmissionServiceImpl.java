package com.dev.codearenaapi.services.implementation;

import com.dev.codearenaapi.dto.SubmissionSummary;
import com.dev.codearenaapi.dto.outbox.SubmissionOutboxPayload;
import com.dev.codearenaapi.dto.submission.SubmissionSummarySlice;
import com.dev.codearenaapi.exceptions.InvalidRequestException;
import com.dev.codearenaapi.exceptions.ResourceNotFoundException;
import com.dev.codearenaapi.judging.LanguageRegistry;
import com.dev.codearenaapi.models.OutboxEvent;
import com.dev.codearenaapi.models.Problem;
import com.dev.codearenaapi.models.Submission;
import com.dev.codearenaapi.models.User;
import com.dev.codearenaapi.models.enums.Language;
import com.dev.codearenaapi.models.enums.SubmissionStatus;
import com.dev.codearenaapi.repositories.OutboxEventRepository;
import com.dev.codearenaapi.repositories.SubmissionRepository;
import com.dev.codearenaapi.repositories.TestCaseRepository;
import com.dev.codearenaapi.services.ProblemService;
import com.dev.codearenaapi.services.SubmissionService;
import com.dev.codearenaapi.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;

@Service
@AllArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final UserService userService;
    private final ProblemService problemService;
    private final SubmissionRepository submissionRepository;
    private final TestCaseRepository testCaseRepository;
    private final LanguageRegistry languageRegistry;
    private final OutboxEventRepository outboxEventRepository;
    private final JsonMapper jsonMapper;

    @Override
    @Transactional
    public Submission createSubmission(String username,
                                       String slug,
                                       String sourceCode,
                                       Language language) {
        User user = userService.findUserByUsername(username);
        Problem problem = problemService.findBySlug(slug);

        languageRegistry.getRequired(language);

        long testCasesCount = testCaseRepository.countByProblem_Id(problem.getId());
        if (testCasesCount == 0)
            throw new InvalidRequestException(
                    "This problem must have at least one test case for judging");

        Submission submission = Submission.builder()
                                          .user(user)
                                          .problem(problem)
                                          .sourceCode(sourceCode)
                                          .language(language)
                                          .status(SubmissionStatus.RUNNING)
                                          .startedAt(Instant.now())
                                          .totalTestCases(Math.toIntExact(testCasesCount))
                                          .build();

        Submission saved = submissionRepository.save(submission);

        OutboxEvent event = OutboxEvent.builder()
                                       .submissionId(saved.getId())
                                       .payload(jsonMapper.writeValueAsString(new SubmissionOutboxPayload(saved.getId())))
                                       .build();
        outboxEventRepository.save(event);
        return saved;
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
