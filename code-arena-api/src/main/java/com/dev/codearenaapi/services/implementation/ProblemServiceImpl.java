package com.dev.codearenaapi.services.implementation;

import com.dev.codearenacommon.exceptions.InvalidRequestException;
import com.dev.codearenacommon.exceptions.ResourceNotFoundException;
import com.dev.codearenacommon.models.Problem;
import com.dev.codearenacommon.models.enums.Difficulty;
import com.dev.codearenacommon.repositories.ProblemRepository;
import com.dev.codearenaapi.services.ProblemService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class ProblemServiceImpl implements ProblemService {

    private final ProblemRepository problemRepository;

    private String generateSlug() {
        return UUID.randomUUID().toString();
    }

    @Override
    public Page<Problem> findAllProblems(String title,
                                         String difficulty,
                                         Integer page,
                                         Integer size) {
        Pageable pageable = PaginationUtils.pageRequest(page, size);
        boolean hasTitle = title != null && !title.isBlank();
        if (difficulty == null || difficulty.isBlank()) {
            return hasTitle
                    ? problemRepository.findByTitleContainingIgnoreCase(title, pageable)
                    : problemRepository.findAll(pageable);
        }

        Difficulty parsedDifficulty;
        try {
            parsedDifficulty = Difficulty.valueOf(difficulty);
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Difficulty must be EASY, MEDIUM, or HARD");
        }
        return hasTitle
                ? problemRepository.findByTitleContainingIgnoreCaseAndDifficulty(title, parsedDifficulty, pageable)
                : problemRepository.findByDifficulty(parsedDifficulty, pageable);
    }

    @Override
    public Problem createProblem(String title,
                                 String description,
                                 String constraints,
                                 String inputFormat,
                                 String outputFormat,
                                 String hints,
                                 Difficulty difficulty,
                                 Integer timeLimitMs,
                                 Integer memoryLimitMb) {

        Problem problem = Problem.builder()
                      .slug(generateSlug())
                      .title(title)
                      .description(description)
                      .constraints(constraints)
                      .inputFormat(inputFormat)
                      .outputFormat(outputFormat)
                      .hints(hints)
                      .difficulty(difficulty)
                      .timeLimitMs(timeLimitMs)
                      .memoryLimitMb(memoryLimitMb)
                      .build();
        try {
            return problemRepository.save(problem);
        } catch (DataIntegrityViolationException e) {
            log.error(e.getMessage());
            throw new RuntimeException("Something went wrong..");
        }
    }

    @Override
    public Problem findBySlug(String slug) {
        return problemRepository.findBySlug(slug)
                                           .orElseThrow(() -> new ResourceNotFoundException("Problem not found"));
    }
}
