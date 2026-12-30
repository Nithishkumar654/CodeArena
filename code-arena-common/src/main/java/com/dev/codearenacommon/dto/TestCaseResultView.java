package com.dev.codearenacommon.dto;

import com.dev.codearenacommon.models.enums.Verdict;

public record TestCaseResultView(
        int seqNumber,
        boolean isSample,
        Verdict verdict,
        String input,
        String expectedOutput,
        String actualOutput
) {
}
