package com.dev.codearenaapi.kafka;

import com.dev.codearenacommon.kafka.KafkaTopics;
import com.dev.codearenacommon.models.OutboxEvent;
import com.dev.codearenaapi.outbox.OutboxClaimService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.TransactionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@EnableScheduling
public class OutboxKafkaRelay {

    private final OutboxClaimService outboxClaimService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final int batchSize;
    private final int maxAttempts;
    private final long baseBackOffSeconds;
    private final Duration leaseTimeout;

    public OutboxKafkaRelay(OutboxClaimService outboxClaimService,
                            KafkaTemplate<String, String> kafkaTemplate,
                            @Value("${outbox.relay.batch-size:20}") int batchSize,
                            @Value("${outbox.relay.max-attempts:5}") int maxAttempts,
                            @Value("${outbox.relay.base-backoff-seconds:5}") long baseBackOffSeconds,
                            @Value("${outbox.relay.lease-timeout-seconds:60}") long leaseTimeout) {
        this.outboxClaimService = outboxClaimService;
        this.kafkaTemplate = kafkaTemplate;
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
        this.baseBackOffSeconds = baseBackOffSeconds;
        this.leaseTimeout = Duration.ofSeconds(leaseTimeout);
    }

    @Scheduled(fixedDelayString = "${outbox.relay.poll-interval-ms:500}")
    public void relayPendingEvents() {
        List<OutboxEvent> claimed = outboxClaimService.claimBatch(batchSize);
        for (OutboxEvent event : claimed) {
            try {
                kafkaTemplate.send(
                        KafkaTopics.SUBMISSION_KAFKA_TOPIC,
                        String.valueOf(event.getSubmissionId()),
                        event.getPayload()
                ).get(5, TimeUnit.SECONDS);

            } catch (Exception e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    return;
                }

                log.warn("Failed to publish outbox event {}: {}",
                        event.getId(), e.getMessage());

                outboxClaimService.markRetryOrFailed(
                        event.getId(),
                        event.getSubmissionId(),
                        "Kafka publish failed " + e.getMessage(),
                        true,
                        maxAttempts,
                        baseBackOffSeconds
                );

                continue;
            }

            try {
                outboxClaimService.markPublished(event.getId());
            } catch (DataAccessException | TransactionException e) {
                log.error("Kafka acknowledged event {}, but marking it published failed",
                        event.getId(), e);
            }
        }
    }

    @Scheduled(fixedDelayString = "${outbox.relay.reaper-interval-ms:30000}")
    public void reclaimStaleLeases() {
        int reclaimed = outboxClaimService.reclaimStaleEvents(leaseTimeout, maxAttempts, batchSize);
        if (reclaimed > 0)
            log.warn("Reclaimed {} stale PROCESSING outbox relay event(s)", reclaimed);
    }
}
