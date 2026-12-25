package com.dev.codearenacommon.repositories;

import com.dev.codearenacommon.models.TestCaseResult;
import com.dev.codearenacommon.models.enums.Verdict;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TestCaseResultRepository extends JpaRepository<TestCaseResult, Long> {
    List<TestCaseResult> findBySubmission_IdOrderByTestCase_SeqNumberAsc(Long submissionId);
    Optional<TestCaseResult> findBySubmission_IdAndTestCase_Id(Long submissionId, Long testcaseId);
    boolean existsBySubmission_IdAndTestCase_Id(Long submissionId, Long testcaseId);
    long countBySubmission_IdAndVerdict(Long submissionId, Verdict verdict);
}
