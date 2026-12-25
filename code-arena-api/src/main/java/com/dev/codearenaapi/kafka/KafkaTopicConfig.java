package com.dev.codearenaapi.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@ConditionalOnProperty(name = "outbox.mode", havingValue = "kafka")
public class KafkaTopicConfig {
    public static final String SUBMISSION_JUDGE_TOPIC = "submission.judge.requested";

    @Bean
    public NewTopic submissionJudgeTopic(
            @Value("${outbox.kafka.partitions:6}") int partitions
    ) {
        return TopicBuilder.name(SUBMISSION_JUDGE_TOPIC)
                           .partitions(partitions)
                           .replicas(1)
                           .build();
    }
}
