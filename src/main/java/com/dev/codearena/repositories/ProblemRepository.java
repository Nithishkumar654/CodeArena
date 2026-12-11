package com.dev.codearena.repositories;

import com.dev.codearena.models.Problem;
import com.dev.codearena.models.enums.Difficulty;
import jakarta.persistence.LockModeType;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProblemRepository extends JpaRepository<Problem, Long> {
    Optional<Problem> findBySlug(String slug);
    boolean  existsBySlug(String slug);
    @NullMarked
    Page<Problem> findAll(Pageable pageable);
    Page<Problem> findByDifficulty(Difficulty difficulty, Pageable pageable);
    Page<Problem> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Problem> findByTitleContainingIgnoreCaseAndDifficulty(String title, Difficulty difficulty, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Problem p where p.slug = :slug")
    Optional<Problem> findBySlugForUpdate(@Param("slug") String slug);
}
