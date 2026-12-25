package com.dev.codearenaapi.controllers;

import com.dev.codearenaapi.dto.testcase.TestCaseRequest;
import com.dev.codearenaapi.dto.testcase.TestCaseResponse;
import com.dev.codearenaapi.mappers.TestCaseMapper;
import com.dev.codearenacommon.models.TestCase;
import com.dev.codearenaapi.services.TestCaseService;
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
