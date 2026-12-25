package com.dev.codearenaapi.services;

import com.dev.codearenacommon.models.Problem;
import com.dev.codearenacommon.models.enums.Difficulty;
import org.springframework.data.domain.Page;

public interface ProblemService {
    Problem createProblem(String title,
                          String description,
                          String constraints,
                          String inputFormat,
                          String outputFormat,
                          String hints,
                          Difficulty difficulty,
                          Integer timeLimitMs,
                          Integer memoryLimitMb
    );

    Problem findBySlug(String slug);

    Page<Problem> findAllProblems(String title, String difficulty, Integer page, Integer size);
}
