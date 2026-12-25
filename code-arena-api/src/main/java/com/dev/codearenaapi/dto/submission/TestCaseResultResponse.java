package com.dev.codearenaapi.dto.submission;

import com.dev.codearenacommon.models.enums.Verdict;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TestCaseResultResponse(
        int seqNumber,
        boolean isSample,
        Verdict verdict,
        String input,
        String expectedOutput,
        String actualOutput
) {
}
