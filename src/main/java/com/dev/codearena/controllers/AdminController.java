package com.dev.codearena.controllers;

import com.dev.codearena.dto.testcase.TestCaseRequest;
import com.dev.codearena.dto.testcase.TestCaseResponse;
import com.dev.codearena.mappers.TestCaseMapper;
import com.dev.codearena.models.TestCase;
import com.dev.codearena.services.TestCaseService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@AllArgsConstructor
public class AdminController {

    private final TestCaseService testCaseService;

    @GetMapping("/check")
    public String check() {
        return "Admin access granted";
    }

    @PostMapping("/problems/{slug}/testcases")
    public ResponseEntity<TestCaseResponse> createTestCase(@PathVariable String slug,
                                                           @Valid @RequestBody TestCaseRequest request) {
        TestCase testCase = testCaseService.createTestCase(slug,
                request.input(),
                request.expectedOutput(),
                request.isSample(),
                request.explanation());

        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(TestCaseMapper.toTestCaseResponse(testCase));
    }
}
