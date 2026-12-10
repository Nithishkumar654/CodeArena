package com.dev.codearena.dto.problem;

import java.util.List;

public record ProblemPageResponse(
        List<ProblemResponse> problems
) {
}
