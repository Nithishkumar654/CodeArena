package com.dev.codearena.services;

import com.dev.codearena.models.TestCaseResult;

import java.util.List;

public interface TestCaseService {
    List<TestCaseResult> getSubmissionResults(Long submissionId);
}
