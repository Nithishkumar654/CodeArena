package com.dev.codearena.controllers;

import com.dev.codearena.dto.submission.SubmissionResponse;
import com.dev.codearena.dto.submission.SubmissionResponseSlice;
import com.dev.codearena.dto.submission.TestCaseResultResponse;
import com.dev.codearena.mappers.SubmissionMapper;
import com.dev.codearena.models.Submission;
import com.dev.codearena.models.TestCaseResult;
import com.dev.codearena.services.SubmissionService;
import com.dev.codearena.services.TestCaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    @Autowired
    private SubmissionService submissionService;
    @Autowired
    private TestCaseService testCaseService;

    @GetMapping("/{id}")
    public ResponseEntity<SubmissionResponse> getSubmissionById(@PathVariable("id") Long id, Authentication  authentication) {
        String username = authentication.getName();
        Submission submission = submissionService.getSubmissionByUser_UsernameAndId(username, id);
        return ResponseEntity.ok().body(SubmissionMapper.toSubmissionResponse(submission));
    }

    @GetMapping("/users/{username}")
    public ResponseEntity<SubmissionResponseSlice> getSubmissions(@PathVariable("username") String username,
                                                                  @RequestParam(required = false) Long cursorId,
                                                                  @RequestParam(defaultValue = "10") Integer size) {
        SubmissionResponseSlice response = submissionService.getAllSubmissions(username, cursorId, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("{id}/results")
    public ResponseEntity<List<TestCaseResultResponse>> getSubmissionResults(@PathVariable("id") Long id) {
        List<TestCaseResult> results = testCaseService.getSubmissionResults(id);
        List<TestCaseResultResponse> response = new ArrayList<>();
        for  (TestCaseResult result : results) {
            response.add(SubmissionMapper.toTestCaseResultResponse(result));
        }
        return ResponseEntity.ok(response);
    }
}
