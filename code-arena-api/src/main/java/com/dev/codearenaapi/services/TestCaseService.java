package com.dev.codearenaapi.services;

import com.dev.codearenacommon.models.TestCase;
import com.dev.codearenacommon.models.TestCaseResult;

import java.util.List;

public interface TestCaseService {
    TestCase createTestCase(String slug, String input, String expectedOutput, Boolean isSample, String explanation);
    List<TestCaseResult> getSubmissionResults(Long submissionId);
    List<TestCase> getSampleCases(String slug);
}
