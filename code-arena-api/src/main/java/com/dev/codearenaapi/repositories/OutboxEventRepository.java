package com.dev.codearenaapi.repositories;

import com.dev.codearenaapi.models.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    @Query(value = """
                SELECT * from outbox_events
                WHERE status = 'PENDING'
                ORDER BY created_at ASC, id ASC
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEvent> findAndLockPendingEvents(@Param("batchSize") int batchSize);

    @Query(value = """
                SELECT * FROM outbox_events
                WHERE status = 'PENDING'
                AND next_attempt_at <= :now
                ORDER BY next_attempt_at ASC, created_at ASC, id ASC
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEvent> findAndLockReadyPendingEvents(@Param("now") Instant now,
                                                    @Param("batchSize") int batchSize);

    @Query(value = """
        SELECT * FROM outbox_events
        WHERE status = 'PROCESSING'
        AND locked_at < :staleBefore
        ORDER BY locked_at ASC, id ASC
        LIMIT :batchSize
        FOR UPDATE SKIP LOCKED
    """, nativeQuery = true)
    List<OutboxEvent> findAndLockStaleProcessingEvents(@Param("staleBefore") Instant staleBefore,
                                                       @Param("batchSize") int batchSize);
}
