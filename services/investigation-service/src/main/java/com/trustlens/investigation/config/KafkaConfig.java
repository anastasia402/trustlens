package com.trustlens.investigation.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;

import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic investigationEventsTopic() {
        return TopicBuilder
            .name("investigation.events")
            .partitions(3)
            .replicas(1)
            .build();
    }

    @Bean
    public NewTopic riskEventsDeadLetterTopic() {
        return TopicBuilder
            .name("risk.events.DLT")
            .partitions(3)
            .replicas(1)
            .build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(
        KafkaTemplate<String, String> kafkaTemplate
    ) {

        var recoverer = new DeadLetterPublishingRecoverer(
            kafkaTemplate,
            (record, exception) -> new TopicPartition(
                record.topic() + ".DLT",
                record.partition()
            )
        );

        recoverer.setFailIfSendResultIsError(true);

        var errorHandler = new DefaultErrorHandler(
            recoverer,
            new FixedBackOff(2000L, 3L)
        );

        errorHandler.addNotRetryableExceptions(
            IllegalArgumentException.class
        );

        return errorHandler;
    }
}
