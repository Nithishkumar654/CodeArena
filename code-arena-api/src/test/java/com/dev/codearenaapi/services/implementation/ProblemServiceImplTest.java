package com.dev.codearenaapi.services.implementation;

import com.dev.codearenacommon.exceptions.InvalidRequestException;
import com.dev.codearenacommon.models.enums.Difficulty;
import com.dev.codearenacommon.repositories.ProblemRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ProblemServiceImplTest {
    private final ProblemRepository repository = mock(ProblemRepository.class);
    private final ProblemServiceImpl service = new ProblemServiceImpl(repository);
    private final PageRequest page = PageRequest.of(1, 10);

    @Test
    void listsAllProblemsWhenFiltersAreOmitted() {
        service.findAllProblems(null, null, 1, 10);
        verify(repository).findAll(page);
    }

    @Test
    void searchesByTitleWhenDifficultyIsBlank() {
        service.findAllProblems("sum", "", 1, 10);
        verify(repository).findByTitleContainingIgnoreCase("sum", page);
    }

    @Test
    void filtersByDifficultyWhenTitleIsBlank() {
        service.findAllProblems(" ", "EASY", 1, 10);
        verify(repository).findByDifficulty(Difficulty.EASY, page);
    }

    @Test
    void appliesBothFiltersTogether() {
        service.findAllProblems("sum", "EASY", 1, 10);
        verify(repository).findByTitleContainingIgnoreCaseAndDifficulty("sum", Difficulty.EASY, page);
    }

    @Test
    void rejectsUnknownDifficultyBeforeQuerying() {
        assertThatThrownBy(() -> service.findAllProblems("sum", "EXTREME", 1, 10))
                .isInstanceOf(InvalidRequestException.class);
        verifyNoInteractions(repository);
    }
}
