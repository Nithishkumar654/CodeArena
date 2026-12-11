package com.dev.codearena.mappers;

import com.dev.codearena.dto.testcase.TestCaseResponse;
import com.dev.codearena.models.TestCase;

public final class TestCaseMapper {
    private TestCaseMapper() {
    }

    public static TestCaseResponse toTestCaseResponse(TestCase testCase) {
        return new TestCaseResponse(
                testCase.getSeqNumber(),
                testCase.getInput(),
                testCase.getExpectedOutput(),
                testCase.getIsSample(),
                testCase.getExplanation()
        );
    }
}
