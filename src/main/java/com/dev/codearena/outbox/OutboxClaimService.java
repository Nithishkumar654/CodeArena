package com.dev.codearena.outbox;

import com.dev.codearena.models.OutboxEvent;
import com.dev.codearena.models.Submission;
import com.dev.codearena.models.enums.OutboxEventStatus;
import com.dev.codearena.models.enums.SubmissionStatus;
import com.dev.codearena.repositories.OutboxEventRepository;
import com.dev.codearena.repositories.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OutboxClaimService {

    private final OutboxEventRepository outboxEventRepository;
    private final SubmissionRepository submissionRepository;

    @Transactional
    public List<OutboxEvent> claimBatch(int batchSize) {
        return claimBatch(batchSize,
                true);
    }

    @Transactional
    public List<OutboxEvent> claimBatch(int batchSize,
                                        boolean markSubmissionsRunning) {
        Instant now = Instant.now();
        List<OutboxEvent> outboxEvents = outboxEventRepository.findAndLockReadyPendingEvents(now,
                batchSize);
        if (outboxEvents.isEmpty())
            return List.of();

        Map<Long, Submission> submissionsById = Map.of();
        if (markSubmissionsRunning) {
            List<Long> submissionIds = outboxEvents.stream()
                                                   .map(OutboxEvent::getSubmissionId)
                                                   .toList();

            submissionsById = submissionRepository.findAllById(submissionIds)
                                                  .stream()
                                                  .collect(Collectors.toMap(
                                                          Submission::getId,
                                                          Function.identity()
                                                  ));
        }

        for (OutboxEvent outboxEvent : outboxEvents) {
            outboxEvent.setStatus(OutboxEventStatus.PROCESSING);
            outboxEvent.setLockedAt(now);
            outboxEvent.setAttemptCount(outboxEvent.getAttemptCount() + 1);

            if (markSubmissionsRunning) {
                Submission submission = submissionsById.get(outboxEvent.getSubmissionId());
                if (submission != null && submission.getStatus() != SubmissionStatus.COMPLETED) {
                    submission.setStatus(SubmissionStatus.RUNNING);
                    if (submission.getStartedAt() == null)
                        submission.setStartedAt(now);
                    submission.setFailureReason(null);
                }
            }
        }

        return outboxEvents;
    }

    @Transactional
    public void markPublished(Long eventId) {
        outboxEventRepository.findById(eventId)
                             .ifPresent(outboxEvent -> {
                                 outboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
                                 outboxEvent.setPublishedAt(Instant.now());
                                 outboxEvent.setLockedAt(null);
                                 outboxEvent.setLastError(null);
                             });
    }

    @Transactional
    public void markRetryOrFailed(Long eventId,
                                  Long submissionId,
                                  String reason,
                                  boolean retryable,
                                  int maxAttempts,
                                  long baseBackOffSeconds) {
        Instant now = Instant.now();
        OutboxEvent event = outboxEventRepository.findById(eventId)
                                                 .orElse(null);
        Submission submission = submissionRepository.findById(submissionId)
                                                    .orElse(null);
        if (event == null) {
            return;
        }

        if (submission != null && submission.getStatus() == SubmissionStatus.COMPLETED) {
            event.setStatus(OutboxEventStatus.PUBLISHED);
            event.setPublishedAt(now);
            event.setLockedAt(null);
            return;
        }

        event.setLockedAt(null);
        event.setLastError(reason);

        if (retryable && event.getAttemptCount() < maxAttempts) {
            long delaySeconds = baseBackOffSeconds * (1L << Math.clamp(event.getAttemptCount() - 1,
                    0,
                    6));
            event.setStatus(OutboxEventStatus.PENDING);
            event.setNextAttemptAt(now.plusSeconds(delaySeconds));
            if (submission != null) {
                submission.setStatus(SubmissionStatus.RETRY_PENDING);
                submission.setFailureReason(reason);
            }
            return;
        }

        event.setStatus(OutboxEventStatus.FAILED);
        if (submission != null) {
            if (submission.getStartedAt() == null)
                submission.setStartedAt(now);
            submission.setStatus(SubmissionStatus.FAILED);
            submission.setFailureReason(reason);
            submission.setCompletedAt(now);
        }
    }

    @Transactional
    public int reclaimStaleEvents(Duration leaseTimeout,
                                  int maxAttempts,
                                  int batchSize) {
        Instant now = Instant.now();
        Instant staleBefore = now.minus(leaseTimeout);
        List<OutboxEvent> stale = outboxEventRepository.findAndLockStaleProcessingEvents(staleBefore,
                batchSize);
        if (stale.isEmpty())
            return 0;

        List<Long> submissionIds = stale.stream()
                                        .map(OutboxEvent::getSubmissionId)
                                        .toList();
        Map<Long, Submission> submissionsById = submissionRepository.findAllById(submissionIds)
                                                                    .stream()
                                                                    .collect(Collectors.toMap(Submission::getId,
                                                                            Function.identity()));

        for (OutboxEvent event : stale) {
            Submission submission = submissionsById.get(event.getSubmissionId());
            if (submission != null && submission.getStatus() == SubmissionStatus.COMPLETED) {
                event.setStatus(OutboxEventStatus.PUBLISHED);
                event.setPublishedAt(now);
                event.setLockedAt(null);
                continue;
            }
            event.setLockedAt(null);
            event.setLastError("Worker Lease Expired");
            if (event.getAttemptCount() < maxAttempts) {
                event.setStatus(OutboxEventStatus.PENDING);
                event.setNextAttemptAt(now);
                if (submission != null) {
                    submission.setStatus(SubmissionStatus.RETRY_PENDING);
                    submission.setFailureReason("Worker Lease Expired. Retrying.");
                }
            } else {
                event.setStatus(OutboxEventStatus.FAILED);
                if (submission != null) {
                    if (submission.getStartedAt() == null)
                        submission.setStartedAt(now);
                    submission.setStatus(SubmissionStatus.FAILED);
                    submission.setFailureReason("Worker lease expired after max attempts");
                    submission.setCompletedAt(now);
                }
            }
        }
        return stale.size();
    }
}
