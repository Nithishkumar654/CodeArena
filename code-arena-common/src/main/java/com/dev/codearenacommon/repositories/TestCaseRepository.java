package com.dev.codearenacommon.repositories;

import com.dev.codearenacommon.models.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    List<TestCase> findByProblem_IdAndIsSampleTrueOrderBySeqNumberAsc(Long problemId);
    List<TestCase> findByProblem_IdOrderBySeqNumberAsc(Long problemId);
    long countByProblem_Id(Long problemId);
    boolean existsByProblem_IdAndSeqNumber(Long problemId, Integer seqNumber);

    @Query("""
        select coalesce(max(tc.seqNumber), 0)
        from TestCase tc
        where tc.problem.id = :problemId
    """)
    int findMaxSeqNumber(@Param("problemId") Long problemId);
}
