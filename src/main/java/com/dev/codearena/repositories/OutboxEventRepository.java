package com.dev.codearena.repositories;

import com.dev.codearena.models.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    @Query (value = """
        SELECT * from outbox_events
        WHERE status = 'PENDING'
        ORDER BY created_at ASC, id ASC
        LIMIT :batchSize
        FOR UPDATE SKIP LOCKED
    """, nativeQuery = true)
    List<OutboxEvent> findAndLockPendingEvents(@Param("batchSize") int batchSize);
}
