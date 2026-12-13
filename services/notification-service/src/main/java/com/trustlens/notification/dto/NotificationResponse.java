package com.trustlens.notification.dto;

import com.trustlens.notification.entity.Notification;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record NotificationResponse(
    UUID id,
    UUID eventId,
    String eventType,
    UUID correlationId,
    String title,
    String message,
    Map<String, Object> payload,
    Instant occurredAt,
    Instant createdAt
) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
            notification.getId(),
            notification.getEventId(),
            notification.getEventType(),
            notification.getCorrelationId(),
            notification.getTitle(),
            notification.getMessage(),
            notification.getPayload(),
            notification.getOccurredAt(),
            notification.getCreatedAt()
        );
    }
}
