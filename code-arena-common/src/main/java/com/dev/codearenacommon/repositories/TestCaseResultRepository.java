package com.dev.codearenacommon.repositories;

import com.dev.codearenacommon.dto.TestCaseResultView;
import com.dev.codearenacommon.models.TestCaseResult;
import com.dev.codearenacommon.models.enums.Verdict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TestCaseResultRepository extends JpaRepository<TestCaseResult, Long> {
    List<TestCaseResult> findBySubmission_IdOrderByTestCase_SeqNumberAsc(Long submissionId);
    Optional<TestCaseResult> findBySubmission_IdAndTestCase_Id(Long submissionId, Long testcaseId);
    boolean existsBySubmission_IdAndTestCase_Id(Long submissionId, Long testcaseId);
    long countBySubmission_IdAndVerdict(Long submissionId, Verdict verdict);

    @Query("""
        SELECT new com.dev.codearenacommon.dto.TestCaseResultView(
                tc.seqNumber,
                tc.isSample,
                tr.verdict,
                CASE WHEN tc.isSample = true THEN tc.input ELSE NULL END,
                CASE WHEN tc.isSample = true THEN tc.expectedOutput ELSE NULL END,
                CASE WHEN tc.isSample = true THEN tr.actualOutput ELSE NULL END
            )
        FROM TestCaseResult tr
        JOIN tr.testCase tc
        WHERE tr.submission.id = :submissionId
        ORDER BY tc.seqNumber ASC
    """)
    List<TestCaseResultView> findResultViewBySubmissionId(@Param("submissionId") Long submissionId);
}
