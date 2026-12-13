package com.trustlens.notification.messaging;

import com.trustlens.notification.dto.EventEnvelope;
import com.trustlens.notification.service.NotificationService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Component
public class NotificationEventConsumer {

    private static final Logger log =
        LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    public NotificationEventConsumer(
        ObjectMapper objectMapper,
        NotificationService notificationService
    ) {
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = {
        "risk.events",
        "investigation.events"
    })
    public void consume(String message) {

        EventEnvelope<Map<String, Object>> event =
            objectMapper.readValue(
                message,
                new TypeReference<
                    EventEnvelope<Map<String, Object>>
                    >() {}
            );

        notificationService.processEvent(event);

        log.info(
            "Processed notification event: {}",
            event.eventId()
        );
    }
}
