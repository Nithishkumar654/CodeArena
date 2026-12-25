package com.dev.codearenaapi.kafka;

import com.dev.codearenacommon.kafka.KafkaTopics;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic submissionJudgeTopic(
            @Value("${outbox.kafka.partitions:6}") int partitions
    ) {
        return TopicBuilder.name(KafkaTopics.SUBMISSION_KAFKA_TOPIC)
                           .partitions(partitions)
                           .replicas(1)
                           .build();
    }
}
