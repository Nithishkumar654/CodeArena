package com.dev.codearena.services.implementation;

import com.dev.codearena.dto.submission.SubmissionResponse;
import com.dev.codearena.dto.submission.SubmissionResponseSlice;
import com.dev.codearena.exceptions.ResourceNotFoundException;
import com.dev.codearena.mappers.SubmissionMapper;
import com.dev.codearena.models.Problem;
import com.dev.codearena.models.Submission;
import com.dev.codearena.models.User;
import com.dev.codearena.models.enums.Language;
import com.dev.codearena.repositories.SubmissionRepository;
import com.dev.codearena.services.ProblemService;
import com.dev.codearena.services.SubmissionService;
import com.dev.codearena.services.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final UserService userService;
    private final ProblemService problemService;
    private final SubmissionRepository submissionRepository;

    @Override
    public Submission createSubmission(String username,
                                       String slug,
                                       String sourceCode,
                                       Language language) {
        User user = userService.findUserByUsername(username);
        Problem problem = problemService.findBySlug(slug);

        Submission submission = Submission.builder()
                         .user(user)
                         .problem(problem)
                         .sourceCode(sourceCode)
                         .language(language)
                         .build();

        try {
            return submissionRepository.save(submission);
        } catch (DataIntegrityViolationException e) {
            log.error(e.getMessage());
            throw new RuntimeException("Something went wrong..");
        }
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
    public Submission getSubmissionByUser_UsernameAndId(String username, Long id) {
        return submissionRepository.findSubmissionByUser_UsernameAndId(username, id)
                                   .orElseThrow(() -> new ResourceNotFoundException("Submission not found.."));
    }
}
