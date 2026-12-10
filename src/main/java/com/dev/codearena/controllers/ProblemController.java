package com.dev.codearena.controllers;

import com.dev.codearena.dto.problem.CreateProblemRequest;
import com.dev.codearena.dto.problem.ProblemPageResponse;
import com.dev.codearena.dto.problem.ProblemResponse;
import com.dev.codearena.dto.submission.CreateSubmissionRequest;
import com.dev.codearena.dto.submission.SubmissionResponse;
import com.dev.codearena.mappers.ProblemMapper;
import com.dev.codearena.mappers.SubmissionMapper;
import com.dev.codearena.models.Problem;
import com.dev.codearena.models.Submission;
import com.dev.codearena.services.ProblemService;
import com.dev.codearena.services.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {
    @Autowired
    private ProblemService problemService;
    @Autowired
    private SubmissionService submissionService;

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
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(SubmissionMapper.toSubmissionResponse(submission));
    }
}
