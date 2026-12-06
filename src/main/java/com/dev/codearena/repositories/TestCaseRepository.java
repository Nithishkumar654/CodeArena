package com.dev.codearena.repositories;

import com.dev.codearena.models.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    List<TestCase> findByProblem_IdAndIsSampleTrueOrderBySeqNumberAsc(Long problemId);
    List<TestCase> findByProblem_IdOrderBySeqNumberAsc(Long problemId);
    long countByProblem_Id(Long problemId);
}
