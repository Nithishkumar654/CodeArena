package com.dev.codearenaapi.mappers;

import com.dev.codearenaapi.dto.testcase.TestCaseResponse;
import com.dev.codearenacommon.models.TestCase;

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
