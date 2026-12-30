package com.dev.codearenacommon.models;

import com.dev.codearenacommon.models.enums.Verdict;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Table (name = "testcase_results", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_submission_testcase",
                columnNames = {
                        "submission_id", "testcase_id"
                }
        )
})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestCaseResult extends BaseClass {
    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "submission_id", nullable = false)
    private Submission submission;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "testcase_id", nullable = false)
    private TestCase testCase;

    @Column (name = "actual_output", nullable = false, columnDefinition = "TEXT")
    private String actualOutput;

    @Enumerated (value = EnumType.STRING)
    @Column (nullable = false)
    private Verdict verdict;

    @Column (name = "execution_time_ms")
    private Long executionTimeMs;
    @Column (name = "memory_usage_bytes")
    private Long memoryUsageBytes;
    @Column (columnDefinition = "TEXT")
    private String stderr;
}
