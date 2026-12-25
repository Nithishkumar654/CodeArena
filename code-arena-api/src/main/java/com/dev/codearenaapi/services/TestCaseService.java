package com.dev.codearenaapi.services;

import com.dev.codearenaapi.models.TestCase;
import com.dev.codearenaapi.models.TestCaseResult;

import java.util.List;

public interface TestCaseService {
    TestCase createTestCase(String slug, String input, String expectedOutput, Boolean isSample, String explanation);
    List<TestCaseResult> getSubmissionResults(Long submissionId);
    List<TestCase> getSampleCases(String slug);
}
