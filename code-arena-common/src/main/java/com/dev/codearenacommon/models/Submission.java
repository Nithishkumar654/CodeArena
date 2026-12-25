package com.dev.codearenacommon.models;

import com.dev.codearenacommon.models.enums.Language;
import com.dev.codearenacommon.models.enums.SubmissionStatus;
import com.dev.codearenacommon.models.enums.Verdict;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table (name = "submissions")
public class Submission extends BaseClass {
    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "user_id", nullable = false)
    private User user;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "problem_id", nullable = false)
    private Problem problem;

    @Column(name = "source_code", nullable = false, columnDefinition = "TEXT")
    private String sourceCode;

    @Enumerated(value = EnumType.STRING)
    @Column (nullable = false)
    private Language language;

    @OneToMany (mappedBy = "submission")
    private List<TestCaseResult> testCaseResults = new ArrayList<>();

    @Enumerated(value = EnumType.STRING)
    @Column (nullable = false)
    @Builder.Default
    private SubmissionStatus status = SubmissionStatus.QUEUED;

    @Enumerated(value = EnumType.STRING)
    private Verdict verdict;

    @Column(name = "passed_test_cases")
    private Integer passedTestCases;
    @Column(name = "total_test_cases")
    private Integer totalTestCases;
    @Column(name = "max_execution_time_ms")
    private Long maxExecutionTimeMs;
    @Column(name = "peak_memory_usage_bytes")
    private Long peakMemoryUsageBytes;

    @Column (name = "compilation_output", columnDefinition = "TEXT")
    private String compilationOutput;
    @Column(name = "started_at")
    private Instant startedAt;
    @Column(name = "completed_at")
    private Instant completedAt;
    @Column (name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;
}
