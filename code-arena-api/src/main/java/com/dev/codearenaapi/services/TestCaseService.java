package com.dev.codearenaapi.services;

import com.dev.codearenacommon.dto.TestCaseResultView;
import com.dev.codearenacommon.models.TestCase;

import java.util.List;

public interface TestCaseService {
    TestCase createTestCase(String slug, String input, String expectedOutput, Boolean isSample, String explanation);
    List<TestCaseResultView> getSubmissionResults(Long submissionId);
    List<TestCase> getSampleCases(String slug);
}
