package com.trustlens.notification.service;

import com.trustlens.notification.dto.EventEnvelope;
import com.trustlens.notification.dto.NotificationResponse;
import com.trustlens.notification.entity.Notification;
import com.trustlens.notification.repository.NotificationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    private NotificationRepository repository;
    private ApplicationEventPublisher publisher;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        repository = mock(NotificationRepository.class);
        publisher = mock(ApplicationEventPublisher.class);

        service = new NotificationService(
            repository,
            new ObjectMapper(),
            publisher
        );
    }

    @Test
    void shouldCreateHighRiskNotification() {

        var event = createEvent("HighRiskDetected");

        mockSuccessfulInsert();

        service.processEvent(event);

        verify(repository).insertIfAbsent(
            any(UUID.class),
            eq(event.eventId()),
            eq("HighRiskDetected"),
            eq(event.correlationId()),
            eq("High-risk entity detected"),
            anyString(),
            anyString(),
            eq(event.timestamp())
        );

        verify(publisher).publishEvent(
            any(NotificationResponse.class)
        );
    }

    @Test
    void shouldCreateCaseOpenedNotification() {

        mockSuccessfulInsert();

        service.processEvent(createEvent("CaseOpened"));

        verify(publisher).publishEvent(
            any(NotificationResponse.class)
        );
    }

    @Test
    void shouldCreateCaseAssignedNotification() {

        mockSuccessfulInsert();

        service.processEvent(createEvent("CaseAssigned"));

        verify(publisher).publishEvent(
            any(NotificationResponse.class)
        );
    }

    @Test
    void shouldCreateCaseResolvedNotification() {

        mockSuccessfulInsert();

        service.processEvent(createEvent("CaseResolved"));

        verify(publisher).publishEvent(
            any(NotificationResponse.class)
        );
    }

    @Test
    void shouldNotPublishDuplicateNotification() {

        when(repository.insertIfAbsent(
            any(), any(), any(), any(),
            any(), any(), any(), any()
        )).thenReturn(0);

        service.processEvent(createEvent("CaseOpened"));

        verifyNoInteractions(publisher);
        verify(repository, never()).findById(any());
    }

    @Test
    void shouldIgnoreUnsupportedEvent() {

        service.processEvent(createEvent("UnknownEvent"));

        verifyNoInteractions(repository, publisher);
    }

    @Test
    void shouldRejectNullEvent() {

        assertThrows(
            IllegalArgumentException.class,
            () -> service.processEvent(null)
        );

        verifyNoInteractions(repository, publisher);
    }

    @Test
    void shouldRejectUnsupportedSchemaVersion() {

        var event = new EventEnvelope<>(
            UUID.randomUUID(),
            "CaseOpened",
            2,
            UUID.randomUUID(),
            Instant.now(),
            Map.<String, Object>of("status", "OPEN")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.processEvent(event)
        );

        verifyNoInteractions(repository, publisher);
    }

    @Test
    void shouldRejectEmptyPayload() {

        var event = new EventEnvelope<>(
            UUID.randomUUID(),
            "CaseOpened",
            1,
            UUID.randomUUID(),
            Instant.now(),
            Map.<String, Object>of()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.processEvent(event)
        );
    }

    @Test
    void shouldRejectMissingEventId() {

        var event = new EventEnvelope<>(
            null,
            "CaseOpened",
            1,
            UUID.randomUUID(),
            Instant.now(),
            Map.<String, Object>of("status", "OPEN")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.processEvent(event)
        );
    }

    private EventEnvelope<Map<String, Object>> createEvent(
        String eventType
    ) {
        return new EventEnvelope<>(
            UUID.randomUUID(),
            eventType,
            1,
            UUID.randomUUID(),
            Instant.now(),
            Map.of(
                "entityId", UUID.randomUUID().toString(),
                "status", "DISMISSED"
            )
        );
    }

    private void mockSuccessfulInsert() {

        when(repository.insertIfAbsent(
            any(), any(), any(), any(),
            any(), any(), any(), any()
        )).thenReturn(1);

        Notification notification = mock(Notification.class);

        when(notification.getId())
            .thenReturn(UUID.randomUUID());

        when(repository.findById(any(UUID.class)))
            .thenReturn(Optional.of(notification));
    }
}
