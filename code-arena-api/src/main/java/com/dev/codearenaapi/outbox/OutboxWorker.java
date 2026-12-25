package com.dev.codearenaapi.outbox;

import com.dev.codearenaapi.judging.SubmissionJudgeExecutor;
import com.dev.codearenaapi.models.OutboxEvent;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;

@Slf4j
@Component
@EnableScheduling
@ConditionalOnProperty(name = "outbox.worker", havingValue = "local", matchIfMissing = true)
public class OutboxWorker {

    private final OutboxClaimService outboxClaimService;
    private final SubmissionJudgeExecutor submissionJudgeExecutor;
    private final ExecutorService executorService;
    private final Semaphore concurrencySlots;
    private final int batchSize;
    private final int maxAttempts;
    private final long baseBackOffSeconds;
    private final Duration leaseTimeout;

    public OutboxWorker(
            OutboxClaimService outboxClaimService,
            SubmissionJudgeExecutor submissionJudgeExecutor,
            @Value("${outbox.worker.threads:4}") int workerThreads,
            @Value("${outbox.worker.batch-size:4}") int batchSize,
            @Value("${outbox.worker.max-attempts:3}") int maxAttempts,
            @Value("${outbox.worker.base-backoff-seconds:5}") long baseBackOffSeconds,
            @Value("${outbox.worker.lease-timeout-seconds:120}") long leaseTimeoutSeconds) {
        this.outboxClaimService = outboxClaimService;
        this.submissionJudgeExecutor = submissionJudgeExecutor;
        this.executorService = Executors.newFixedThreadPool(workerThreads);
        this.concurrencySlots = new Semaphore(maxAttempts);
        this.maxAttempts = maxAttempts;
        this.baseBackOffSeconds = baseBackOffSeconds;
        this.batchSize = batchSize;
        this.leaseTimeout = Duration.ofSeconds(leaseTimeoutSeconds);
    }

    @Scheduled(fixedDelayString = "${outbox.worker.poll-interval-ms:500}")
    public void pollAndDispatch() {
        int available = concurrencySlots.availablePermits();
        if (available <= 0) return;
        List<OutboxEvent> claimed = outboxClaimService.claimBatch(Math.min(available,
                batchSize));
        for (OutboxEvent event : claimed) {
            if (!concurrencySlots.tryAcquire()) break;
            try {
                executorService.execute(() -> processEvent(event));
            } catch (RejectedExecutionException e) {
                concurrencySlots.release();
                log.warn("Outbox worker shutting down, skipping dispatch for event {}",
                        event.getId());
            }
        }
    }

    @Scheduled(fixedDelayString = "${outbox.worker.reaper-interval-ms:30000}")
    public void reclaimStaleLeases() {
        int reclaimed = outboxClaimService.reclaimStaleEvents(leaseTimeout,
                maxAttempts,
                batchSize);
        if (reclaimed > 0)
            log.warn("Reclaimed {} stale PROCESSING outbox event(s)",
                    reclaimed);
    }

    private void processEvent(OutboxEvent event) {
        try {
            submissionJudgeExecutor.judge(event.getSubmissionId());
            outboxClaimService.markPublished(event.getId());
        } catch (RestClientException | IllegalStateException e) {
            log.warn("Transient judging failure for submission {} (event {}, attempt {}): {}",
                    event.getSubmissionId(),
                    event.getId(),
                    event.getAttemptCount(),
                    e.getMessage());
            outboxClaimService.markRetryOrFailed(event.getId(),
                    event.getSubmissionId(),
                    safeReason(e, "Transient judging failed"),
                    true,
                    maxAttempts,
                    baseBackOffSeconds);
        } catch (Exception e) {
            log.error("Non-retryable judging failure for submission {} (event {})",
                    event.getSubmissionId(),
                    event.getId(),
                    e);
            outboxClaimService.markRetryOrFailed(
                    event.getId(),
                    event.getSubmissionId(),
                    safeReason(e, "Unexpected judging error"),
                    false,
                    maxAttempts,
                    baseBackOffSeconds
            );
        } finally {
            concurrencySlots.release();
        }
    }

    private static String safeReason(Exception e, String fallback) {
        String msg = e.getMessage();
        return (msg == null || msg.isBlank()) ? fallback : msg;
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(15, TimeUnit.SECONDS))
                executorService.shutdownNow();
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
