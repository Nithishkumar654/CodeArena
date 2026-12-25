package com.dev.codearenaapi.dto.problem;

import java.util.List;

public record ProblemPageResponse(
        List<ProblemResponse> problems
) {
}
