package com.dev.codearena.dto.testcase;

public record TestCaseResponse(
        int seqNumber,
        String input,
        String expectedOutput,
        boolean isSample,
        String explanation
) {
}
