package com.trustlens.investigation.messaging;

import com.trustlens.investigation.entity.OutboxMessage;
import com.trustlens.investigation.repository.OutboxMessageRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {

    private static final Logger log =
        LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxMessageRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(
        OutboxMessageRepository outboxRepository,
        KafkaTemplate<String, String> kafkaTemplate,
        ObjectMapper objectMapper
    ) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(
        fixedDelayString =
            "${trustlens.outbox.poll-interval-ms:2000}"
    )
    @Transactional
    public void publishPendingMessages() {

        List<OutboxMessage> messages =
            outboxRepository
                .findTop50ByPublishedAtIsNullOrderByCreatedAtAsc();

        for (OutboxMessage message : messages) {

            try {
                String key = extractKey(message);

                kafkaTemplate.send(
                    message.getRoutingKey(),
                    key,
                    message.getPayload()
                ).get(10, TimeUnit.SECONDS);

                message.markPublished();

                log.info(
                    "Published investigation event: {}",
                    message.getId()
                );

            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

                message.markFailed("Publishing interrupted");

                return;

            } catch (Exception exception) {

                message.markFailed(exception.getMessage());

                log.warn(
                    "Failed to publish outbox message {}: {}",
                    message.getId(),
                    exception.getMessage()
                );

                return;
            }
        }
    }

    private String extractKey(OutboxMessage message) {

        var json = objectMapper.readTree(
            message.getPayload()
        );

        return json.path("payload")
            .path("investigationId")
            .asText(message.getId().toString());
    }
}
