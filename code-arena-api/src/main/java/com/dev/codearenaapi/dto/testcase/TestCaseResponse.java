package com.dev.codearenaapi.dto.testcase;

public record TestCaseResponse(
        int seqNumber,
        String input,
        String expectedOutput,
        boolean isSample,
        String explanation
) {
}
