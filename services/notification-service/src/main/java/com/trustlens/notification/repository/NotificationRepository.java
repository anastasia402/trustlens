package com.trustlens.notification.repository;

import com.trustlens.notification.entity.Notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface NotificationRepository
    extends JpaRepository<Notification, UUID> {

    Page<Notification> findByEventType(
        String eventType,
        Pageable pageable
    );

    Page<Notification> findByCorrelationId(
        UUID correlationId,
        Pageable pageable
    );

    long countByEventType(String eventType);

    @Modifying
    @Query(value = """
        INSERT INTO notifications (
            id,
            event_id,
            event_type,
            correlation_id,
            title,
            message,
            payload,
            occurred_at,
            created_at
        )
        VALUES (
            :id,
            :eventId,
            :eventType,
            :correlationId,
            :title,
            :message,
            CAST(:payload AS jsonb),
            :occurredAt,
            CURRENT_TIMESTAMP
        )
        ON CONFLICT (event_id) DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(
        @Param("id") UUID id,
        @Param("eventId") UUID eventId,
        @Param("eventType") String eventType,
        @Param("correlationId") UUID correlationId,
        @Param("title") String title,
        @Param("message") String message,
        @Param("payload") String payload,
        @Param("occurredAt") Instant occurredAt
    );
}
