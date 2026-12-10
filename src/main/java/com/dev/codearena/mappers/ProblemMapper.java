package com.dev.codearena.mappers;

import com.dev.codearena.dto.problem.ProblemResponse;
import com.dev.codearena.models.Problem;

public final class ProblemMapper {
    private ProblemMapper() {}

    public static ProblemResponse toProblemResponse(Problem problem) {
        return new ProblemResponse(
                problem.getId(),
                problem.getSlug(),
                problem.getTitle(),
                problem.getDescription(),
                problem.getConstraints(),
                problem.getInputFormat(),
                problem.getOutputFormat(),
                problem.getHints(),
                problem.getDifficulty(),
                problem.getTimeLimitMs(),
                problem.getMemoryLimitMb()
        );
    }
}
