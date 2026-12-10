package com.dev.codearena.controllers;

import com.dev.codearena.dto.submission.SubmissionResponse;
import com.dev.codearena.dto.submission.SubmissionResponseSlice;
import com.dev.codearena.mappers.SubmissionMapper;
import com.dev.codearena.models.Submission;
import com.dev.codearena.services.SubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    @Autowired
    private SubmissionService submissionService;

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
}
