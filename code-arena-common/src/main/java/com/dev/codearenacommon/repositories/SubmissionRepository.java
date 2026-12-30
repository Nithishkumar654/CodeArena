package com.dev.codearenacommon.repositories;

import com.dev.codearenacommon.dto.SubmissionSummary;
import com.dev.codearenacommon.models.Submission;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/*
*
* Difference between Page<>, Slice<>, List<>
Feature	           Page<T>	Slice<T>	List<T>
Retrieved records	Yes	      Yes	     Yes
Supports Pageable	Yes	      Yes	     Yes.0
Total record count	Yes	      No         No
Total page count	Yes	      No      	 No
hasNext()	        Yes       Yes        No
May execute
a count query	    Yes	      No         No
* */

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Submission s WHERE s.id = :id")
    Optional<Submission> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT new com.dev.codearenacommon.dto.SubmissionSummary(
                s.id,
                s.problem.title,
                s.language,
                s.status,
                s.verdict,
                s.maxExecutionTimeMs
            ) FROM Submission s
            WHERE s.user.id = :userId
            ORDER BY s.id DESC
            """)
    Slice<SubmissionSummary> findUserSubmissionSummaries(@Param("userId") Long userId,
                                                         Pageable pageable);

    @Query("""
            SELECT new com.dev.codearenacommon.dto.SubmissionSummary(
                    s.id,
                    s.problem.title,
                    s.language,
                    s.status,
                    s.verdict,
                    s.maxExecutionTimeMs
            ) FROM Submission s
            WHERE s.user.id = :userId
            AND s.id < :cursorId
            ORDER BY s.id DESC
            """)
    Slice<SubmissionSummary> findUserSubmissionSummariesBefore(@Param("userId") Long userId,
                                                               @Param("cursorId") Long cursorId,
                                                               Pageable pageable);

    @Query("""
                SELECT new com.dev.codearenacommon.dto.SubmissionSummary(
                    s.id,
                    s.problem.title,
                    s.language,
                    s.status,
                    s.verdict,
                    s.maxExecutionTimeMs
                ) FROM Submission s
                WHERE s.user.id = :userId
                AND s.problem.id = :problemId
                AND s.id < :cursorId
                ORDER BY s.id DESC   
            """)
    Slice<SubmissionSummary> findSubmissionDetails(@Param("userId") Long userId,
                                                   @Param("problemId") Long problemId,
                                                   @Param("cursorId") Long cursorId,
                                                   Pageable pageable);

    @Query("SELECT s FROM Submission s JOIN FETCH s.problem WHERE s.id = :id")
    Optional<Submission> findByIdWithProblem(@Param("id") Long id);

    // User submissions
    Slice<Submission> findByUser_IdOrderByIdDesc(Long userId,
                                                 Pageable pageable);

    Slice<Submission> findByUser_IdAndIdLessThanOrderByIdDesc(Long userId,
                                                              Long cursorId,
                                                              Pageable pageable);

    // Problem submissions
    Slice<Submission> findByProblem_IdOrderByIdDesc(Long problemId,
                                                    Pageable pageable);

    Slice<Submission> findByProblem_IdAndIdLessThanOrderByIdDesc(Long problemId,
                                                                 Long cursorId,
                                                                 Pageable pageable);

    // User submissions for a specific problem
    Slice<Submission> findByUser_IdAndProblem_IdOrderByIdDesc(Long userId,
                                                              Long problemId,
                                                              Pageable pageable);

    Slice<Submission> findByUser_IdAndProblem_IdAndIdLessThanOrderByIdDesc(Long userId,
                                                                           Long problemId,
                                                                           Long cursorId,
                                                                           Pageable pageable);

//    @Query("""
//        SELECT s FROM Submission s
//        WHERE s.user.id = :userId
//        AND (:cursorId IS NULL OR s.id < :cursorId)
//        ORDER BY s.id DESC
//    """)
//    Slice<Submission> findUserSubmissions(
//            @Param("userId") Long userId,
//            @Param("cursorId") Long cursorId,
//            Pageable pageable
//    );
//
//    @Query("""
//        SELECT s FROM Submission s
//        WHERE s.user.id = :userId
//        AND s.problem.id = :problemId
//        AND (:cursorId IS NULL OR s.id < :cursorId)
//        ORDER BY s.id DESC
//    """)
//    Slice<Submission> findUserProblemSubmissions(
//            @Param("userId") Long userId,
//            @Param("problemId") Long problemId,
//            @Param("cursorId") Long cursorId,
//            Pageable pageable
//    );
}