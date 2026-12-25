package com.dev.codearenaworker.kafka;


import com.dev.codearenacommon.dto.outbox.SubmissionOutboxPayload;
import com.dev.codearenaworker.judging.SubmissionJudgeExecutor;
import com.dev.codearenacommon.kafka.KafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
@Slf4j
@RequiredArgsConstructor
public class SubmissionKafkaConsumer {
    private final SubmissionJudgeExecutor submissionJudgeExecutor;
    private final JsonMapper jsonMapper;

    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 5000L, multiplier = 3.0),
            numPartitions = "${outbox.kafka.partitions:6}",
            replicationFactor = "1",
            include = {RestClientException.class, IllegalStateException.class},
            dltStrategy = DltStrategy.FAIL_ON_ERROR
    )
    @KafkaListener(
            topics = KafkaTopics.SUBMISSION_KAFKA_TOPIC,
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${outbox.kafka.concurrency:3}"
    )
    public void onMessage(String payload,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        SubmissionOutboxPayload event = jsonMapper.readValue(payload,
                SubmissionOutboxPayload.class);
        Long submissionId = event.submissionId();
        log.info("Consumed submission {} from topic {}",
                submissionId,
                topic);

        submissionJudgeExecutor.markRunning(submissionId);
        try {
            submissionJudgeExecutor.judge(submissionId);
        } catch (RestClientException | IllegalStateException e) {
            log.warn("Transient Piston failure for submission {} on topic {}: {}",
                    submissionId,
                    topic,
                    e.getMessage());
            submissionJudgeExecutor.markRetryPending(submissionId,
                    safeReason(e,
                            "Transient judging failure"));
            throw e;
        }
    }

    @DltHandler
    public void onDeadLetter(String payload, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {

        SubmissionOutboxPayload event;
        try {
            event = jsonMapper.readValue(payload, SubmissionOutboxPayload.class);
        } catch (JacksonException e) {
            log.error("Invalid DLT payload on topic {}", topic, e);
            return;
        }

        if (event == null || event.submissionId() == null) {
            log.error("Missing submission ID in DLT message on topic {}", topic);
            return;
        }

        Long submissionId = event.submissionId();

        log.error("Submission {} reached DLT {}", submissionId, topic);

        submissionJudgeExecutor.markFailed(submissionId,
                "Judging failed. Message reached dead-letter topic"
        );
    }

    private static String safeReason(Exception e,
                                     String fallback) {
        String msg = e.getMessage();
        return (msg == null || msg.isBlank()) ? fallback : msg;
    }
}
