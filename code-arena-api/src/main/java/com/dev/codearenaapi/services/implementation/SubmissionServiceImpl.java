package com.dev.codearenaapi.services.implementation;

import com.dev.codearenacommon.dto.SubmissionSummary;
import com.dev.codearenacommon.dto.outbox.SubmissionOutboxPayload;
import com.dev.codearenaapi.dto.submission.SubmissionSummarySlice;
import com.dev.codearenacommon.exceptions.InvalidRequestException;
import com.dev.codearenacommon.exceptions.ResourceNotFoundException;
import com.dev.codearenacommon.language.LanguageRegistry;
import com.dev.codearenacommon.models.OutboxEvent;
import com.dev.codearenacommon.models.Problem;
import com.dev.codearenacommon.models.Submission;
import com.dev.codearenacommon.models.User;
import com.dev.codearenacommon.models.enums.Language;
import com.dev.codearenacommon.models.enums.SubmissionStatus;
import com.dev.codearenacommon.repositories.OutboxEventRepository;
import com.dev.codearenacommon.repositories.SubmissionRepository;
import com.dev.codearenacommon.repositories.TestCaseRepository;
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
                                          .status(SubmissionStatus.QUEUED)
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
