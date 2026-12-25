package com.dev.codearenaapi.controllers;

import com.dev.codearenaapi.dto.problem.CreateProblemRequest;
import com.dev.codearenaapi.dto.problem.ProblemPageResponse;
import com.dev.codearenaapi.dto.problem.ProblemResponse;
import com.dev.codearenaapi.dto.submission.CreateSubmissionRequest;
import com.dev.codearenaapi.dto.submission.SubmissionResponse;
import com.dev.codearenaapi.dto.testcase.TestCaseResponse;
import com.dev.codearenaapi.mappers.ProblemMapper;
import com.dev.codearenaapi.mappers.SubmissionMapper;
import com.dev.codearenaapi.mappers.TestCaseMapper;
import com.dev.codearenacommon.models.Problem;
import com.dev.codearenacommon.models.Submission;
import com.dev.codearenaapi.services.ProblemService;
import com.dev.codearenaapi.services.SubmissionService;
import com.dev.codearenaapi.services.TestCaseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {
    @Autowired
    private ProblemService problemService;
    @Autowired
    private SubmissionService submissionService;
    @Autowired
    private TestCaseService testCaseService;

    @GetMapping("/{slug}")
    public ResponseEntity<ProblemResponse> getProblems(@PathVariable("slug") String slug) {
        Problem problem = problemService.findBySlug(slug);
        ProblemResponse response = ProblemMapper.toProblemResponse(problem);
        return ResponseEntity.status(HttpStatus.OK)
                             .body(response);
    }

    @GetMapping
    public ResponseEntity<ProblemPageResponse> getProblems(@RequestParam(required = false) String title,
                                                           @RequestParam(required = false) String difficulty,
                                                           @RequestParam(defaultValue = "0") Integer page,
                                                           @RequestParam(defaultValue = "50") Integer size) {
        Page<Problem> problemsPage = problemService.findAllProblems(title,
                difficulty,
                page,
                size);
        ProblemPageResponse response = new ProblemPageResponse(new ArrayList<>());
        for (Problem problem : problemsPage.getContent()) {
            response.problems()
                    .add(ProblemMapper.toProblemResponse(problem));
        }
        return ResponseEntity.status(HttpStatus.OK)
                             .body(response);
    }

    @PostMapping
    public ResponseEntity<ProblemResponse> createProblem(@Valid @RequestBody
                                                         CreateProblemRequest request) {
        Problem problem = problemService.createProblem(request.title(),
                request.description(),
                request.constraints(),
                request.inputFormat(),
                request.outputFormat(),
                request.hints(),
                request.difficulty(),
                request.timeLimitMs(),
                request.memoryLimitMb());
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(ProblemMapper.toProblemResponse(problem));
    }

    @PostMapping("/{slug}/submission")
    public ResponseEntity<SubmissionResponse> submitCode(@PathVariable("slug") String slug,
                                                         @Valid @RequestBody CreateSubmissionRequest request,
                                                         Authentication authentication) {
        String username = authentication.getName();
        Submission submission = submissionService.createSubmission(username,
                slug,
                request.code(),
                request.language());
        URI location = URI.create("/api/submissions/" + submission.getId());
        return ResponseEntity.accepted().
                             location(location)
                             .body(SubmissionMapper.toSubmissionResponse(submission));
    }

    @GetMapping("/{slug}/samples")
    public ResponseEntity<List<TestCaseResponse>> getSampleCases(@PathVariable("slug") String slug) {
        List<TestCaseResponse> samples = testCaseService.getSampleCases(slug)
                                                        .stream()
                                                        .map(TestCaseMapper::toTestCaseResponse)
                                                        .toList();
        return ResponseEntity.ok(samples);
    }
}
