package com.dev.codearena.models;

import com.dev.codearena.models.enums.OutboxEventStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@Table (name = "outbox_events")
public class OutboxEvent extends  BaseClass {
    @Column (name = "submission_id", nullable = false)
    private Long submissionId;
    @Column (nullable = false, columnDefinition = "TEXT")
    private String payload;
    @Enumerated (value = EnumType.STRING)
    @Column (nullable = false)
    private OutboxEventStatus status = OutboxEventStatus.PENDING;
    @Column (name = "attempt_count", nullable = false)
    private Integer attemptCount = 0;
    @Column (name = "published_at")
    private Instant publishedAt;
}
