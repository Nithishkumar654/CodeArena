package com.dev.codearenacommon.models;

import com.dev.codearenacommon.models.enums.OutboxEventStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table (name = "outbox_events")
public class OutboxEvent extends BaseClass {
    @Column (name = "submission_id", nullable = false)
    private Long submissionId;
    @Column (nullable = false, columnDefinition = "TEXT")
    private String payload;
    @Builder.Default
    @Enumerated (value = EnumType.STRING)
    @Column (nullable = false)
    private OutboxEventStatus status = OutboxEventStatus.PENDING;
    @Builder.Default
    @Column (name = "attempt_count", nullable = false)
    private Integer attemptCount = 0;
    @Builder.Default
    @Column (name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt = Instant.now();
    @Column (name = "locked_at")
    private Instant lockedAt;
    @Column (name = "last_error", columnDefinition = "TEXT")
    private String lastError;
    @Column (name = "published_at")
    private Instant publishedAt;
}
