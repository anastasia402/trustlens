package com.trustlens.notification.service;

import com.trustlens.notification.dto.EventEnvelope;
import com.trustlens.notification.dto.NotificationResponse;
import com.trustlens.notification.repository.NotificationRepository;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository repository;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher eventPublisher;

    public NotificationService(
        NotificationRepository repository,
        ObjectMapper objectMapper,
        ApplicationEventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void processEvent(
        EventEnvelope<Map<String, Object>> event
    ) {
        validateEvent(event);

        String title;
        String message;

        switch (event.eventType()) {
            case "HighRiskDetected" -> {
                title = "High-risk entity detected";
                message = "A high-risk assessment was generated.";
            }

            case "CaseOpened" -> {
                title = "New investigation";
                message = "A new investigation was opened.";
            }

            case "CaseAssigned" -> {
                title = "Investigation assigned";
                message = "An investigation was assigned to an analyst.";
            }

            case "CaseResolved" -> {
                title = "Investigation resolved";
                message = "Investigation decision: "
                    + event.payload().get("status");
            }

            default -> {
                return;
            }
        }

        UUID notificationId = UUID.randomUUID();

        int inserted = repository.insertIfAbsent(
            notificationId,
            event.eventId(),
            event.eventType(),
            event.correlationId(),
            title,
            message,
            objectMapper.writeValueAsString(event.payload()),
            event.timestamp()
        );

        if (inserted == 0) {
            return;
        }

        NotificationResponse notification = repository
            .findById(notificationId)
            .map(NotificationResponse::from)
            .orElseThrow();

        eventPublisher.publishEvent(notification);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getAll(
        String eventType,
        Pageable pageable
    ) {
        if (eventType == null || eventType.isBlank()) {
            return repository.findAll(pageable)
                .map(NotificationResponse::from);
        }

        return repository.findByEventType(eventType, pageable)
            .map(NotificationResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getByCorrelationId(
        UUID correlationId,
        Pageable pageable
    ) {
        return repository
            .findByCorrelationId(correlationId, pageable)
            .map(NotificationResponse::from);
    }

    private void validateEvent(
        EventEnvelope<Map<String, Object>> event
    ) {
        if (event == null
            || event.eventId() == null
            || event.correlationId() == null
            || event.timestamp() == null
            || event.eventType() == null
            || event.eventType().isBlank()
            || event.schemaVersion() != 1
            || event.payload() == null
            || event.payload().isEmpty()) {

            throw new IllegalArgumentException(
                "Invalid notification event"
            );
        }
    }
}
