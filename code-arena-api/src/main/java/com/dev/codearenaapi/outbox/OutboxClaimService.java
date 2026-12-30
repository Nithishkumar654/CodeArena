package com.dev.codearenaapi.outbox;

import com.dev.codearenacommon.models.OutboxEvent;
import com.dev.codearenacommon.models.Submission;
import com.dev.codearenacommon.models.enums.OutboxEventStatus;
import com.dev.codearenacommon.models.enums.SubmissionStatus;
import com.dev.codearenacommon.repositories.OutboxEventRepository;
import com.dev.codearenacommon.repositories.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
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
        Instant now = Instant.now();

        List<OutboxEvent> events =
                outboxEventRepository.findAndLockReadyPendingEvents(
                        now, batchSize
                );

        for (OutboxEvent event : events) {
            event.setStatus(OutboxEventStatus.PROCESSING);
            event.setLockedAt(now);
            event.setAttemptCount(event.getAttemptCount() + 1);
        }

        return events;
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
        Submission submission = submissionRepository.findByIdForUpdate(submissionId)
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
            if (submission != null && submission.getStatus() != SubmissionStatus.RUNNING) {
                submission.setStatus(SubmissionStatus.RETRY_PENDING);
                submission.setFailureReason("Submission dispatch temporarily delayed. Retrying.");
            }
            return;
        }

        event.setStatus(OutboxEventStatus.FAILED);
        if (submission != null && submission.getStatus() != SubmissionStatus.RUNNING) {
            if (submission.getStartedAt() == null)
                submission.setStartedAt(now);
            submission.setStatus(SubmissionStatus.FAILED);
            submission.setFailureReason("Submission could not be queued for judging.");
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
                if (submission != null && submission.getStatus() != SubmissionStatus.RUNNING) {
                    submission.setStatus(SubmissionStatus.RETRY_PENDING);
                    submission.setFailureReason("Submission dispatch temporarily delayed. Retrying.");
                }
            } else {
                event.setStatus(OutboxEventStatus.FAILED);
                if (submission != null && submission.getStatus() != SubmissionStatus.RUNNING) {
                    if (submission.getStartedAt() == null)
                        submission.setStartedAt(now);
                    submission.setStatus(SubmissionStatus.FAILED);
                    submission.setFailureReason("Submission could not be queued for judging.");
                    submission.setCompletedAt(now);
                }
            }
        }
        return stale.size();
    }
}
