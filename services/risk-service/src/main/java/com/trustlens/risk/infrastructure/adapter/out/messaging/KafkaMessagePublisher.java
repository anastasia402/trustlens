package com.trustlens.risk.infrastructure.adapter.out.messaging;

import com.trustlens.risk.domain.model.OutboxMessage;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.TimeUnit;

@Component
public class KafkaMessagePublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaMessagePublisher(
        KafkaTemplate<String, String> kafkaTemplate,
        ObjectMapper objectMapper
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(OutboxMessage message)
        throws Exception {

        var payload = objectMapper
            .readTree(message.payload())
            .path("payload");

        String key = payload.path("sellerId").asText();

        if (key == null || key.isBlank()) {
            key = message.id().toString();
        }

        kafkaTemplate.send(
            message.routingKey(),
            key,
            message.payload()
        ).get(10, TimeUnit.SECONDS);
    }
}
