package com.dev.codearenacommon.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table (name = "testcases", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_testcase_problem_seq",
                columnNames = {"problem_id", "seq_number"}
        )
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestCase extends BaseClass {
    @Column (name = "seq_number", nullable = false)
    private Integer seqNumber;
    @Column (nullable = false, columnDefinition = "TEXT")
    private String input;
    @Column (name = "expected_output", nullable = false, columnDefinition = "TEXT")
    private String expectedOutput;
    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "problem_id", nullable = false)
    private Problem problem;
    @Column(name = "is_sample", nullable = false)
    private Boolean isSample;
    @Column (columnDefinition = "TEXT")
    private String explanation;
}
