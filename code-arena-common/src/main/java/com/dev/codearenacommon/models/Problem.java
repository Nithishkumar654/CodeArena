package com.dev.codearenacommon.models;

import com.dev.codearenacommon.models.enums.Difficulty;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table (name = "problems")
public class Problem extends BaseClass {
    @Column (nullable = false, unique = true)
    private String slug;
    @Column(nullable = false)
    private String title;
    @Column (nullable = false, columnDefinition = "TEXT")
    private String description;
    @Column (nullable = false, columnDefinition = "TEXT")
    private String constraints;
    @Column (name = "input_format", columnDefinition = "TEXT")
    private String inputFormat;
    @Column (name = "output_format", columnDefinition = "TEXT")
    private String outputFormat;
    @Column (columnDefinition = "TEXT")
    private String hints;
    @OneToMany (mappedBy = "problem")
    @OrderBy ("seqNumber ASC")
    private List<TestCase> testCases = new ArrayList<>();

    @Enumerated(value = EnumType.STRING)
    @Column (nullable = false)
    private Difficulty difficulty;

    @Column (name = "time_limit_ms", nullable = false)
    private Integer timeLimitMs;
    @Column (name = "memory_limit_mb", nullable = false)
    private Integer memoryLimitMb;
}
