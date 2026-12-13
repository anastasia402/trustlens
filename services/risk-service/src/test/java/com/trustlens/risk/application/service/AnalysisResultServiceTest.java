package com.trustlens.risk.application.service;

import com.trustlens.risk.application.port.out.*;
import com.trustlens.risk.domain.event.AnalysisResultPayload;
import com.trustlens.risk.domain.event.EventEnvelope;
import com.trustlens.risk.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnalysisResultServiceTest {

    private ProcessedEventRepository processedEvents;
    private AnalysisRequestRepository requests;
    private RiskAssessmentRepository assessments;
    private HighRiskEventPublisher publisher;
    private AnalysisResultService service;

    private AnalysisRequest request;
    private EventEnvelope<AnalysisResultPayload> event;

    @BeforeEach
    void setUp() {
        processedEvents = mock(ProcessedEventRepository.class);
        requests = mock(AnalysisRequestRepository.class);
        assessments = mock(RiskAssessmentRepository.class);
        publisher = mock(HighRiskEventPublisher.class);

        service = new AnalysisResultService(
            processedEvents,
            requests,
            assessments,
            new AnalysisResultValidator(),
            publisher
        );

        request = new AnalysisRequest(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            EntityType.LISTING,
            AnalysisStatus.PENDING,
            UUID.randomUUID(),
            Instant.now(),
            null
        );

        AnalysisResultPayload payload =
            new AnalysisResultPayload(
                request.id(),
                request.entityId(),
                request.sellerId(),
                request.entityType(),
                new BigDecimal("95.456"),
                RiskLevel.HIGH,
                "Synthetic test fixture",
                "RESIDUAL_PERCENTILE",
                "test-model-v1",
                "synthetic-test-dataset",
                Map.of("referenceSampleSize", 1000)
            );

        event = new EventEnvelope<>(
            UUID.randomUUID(),
            "AnalysisCompleted",
            1,
            request.correlationId(),
            Instant.now(),
            payload
        );
    }

    private void configureValidRequest() {
        when(processedEvents.register(
            event.eventId(),
            event.eventType()
        )).thenReturn(true);

        when(requests.findById(request.id()))
            .thenReturn(Optional.of(request));
    }

    @Test
    void shouldProcessValidAnalysisResult() {
        configureValidRequest();

        when(requests.markCompleted(request.id()))
            .thenReturn(true);

        service.handleResult(event);

        ArgumentCaptor<RiskAssessment> captor =
            ArgumentCaptor.forClass(RiskAssessment.class);

        verify(assessments).save(captor.capture());

        RiskAssessment assessment = captor.getValue();

        assertEquals(
            request.id(),
            assessment.analysisRequestId()
        );

        assertEquals(
            new BigDecimal("95.46"),
            assessment.riskScore()
        );

        assertEquals(RiskLevel.HIGH, assessment.riskLevel());

        assertEquals(
            event.payload().modelVersion(),
            assessment.modelVersion()
        );

        assertEquals(
            event.payload().datasetVersion(),
            assessment.datasetVersion()
        );

        assertEquals(
            event.payload().scoringMethod(),
            assessment.scoringMethod()
        );

        assertEquals(
            event.payload().statisticalMetrics(),
            assessment.statisticalMetrics()
        );

        verify(requests).markCompleted(request.id());

        verify(publisher).publishIfHighRisk(
            request,
            assessment
        );
    }

    @Test
    void shouldIgnoreDuplicateEvent() {
        when(processedEvents.register(
            event.eventId(),
            event.eventType()
        )).thenReturn(false);

        service.handleResult(event);

        verifyNoInteractions(
            requests,
            assessments,
            publisher
        );
    }

    @Test
    void shouldRejectUnknownAnalysisRequest() {
        when(processedEvents.register(
            event.eventId(),
            event.eventType()
        )).thenReturn(true);

        when(requests.findById(request.id()))
            .thenReturn(Optional.empty());

        assertThrows(
            IllegalArgumentException.class,
            () -> service.handleResult(event)
        );

        verifyNoInteractions(assessments, publisher);

        verify(requests, never())
            .markCompleted(any());
    }

    @Test
    void shouldIgnoreAlreadyProcessedRequest() {
        configureValidRequest();

        when(requests.markCompleted(request.id()))
            .thenReturn(false);

        service.handleResult(event);

        verifyNoInteractions(assessments, publisher);
    }

    @Test
    void shouldRejectMismatchedCorrelationId() {
        configureValidRequest();

        EventEnvelope<AnalysisResultPayload> invalidEvent =
            new EventEnvelope<>(
                event.eventId(),
                event.eventType(),
                event.schemaVersion(),
                UUID.randomUUID(),
                event.timestamp(),
                event.payload()
            );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.handleResult(invalidEvent)
        );

        verify(requests, never())
            .markCompleted(any());

        verifyNoInteractions(assessments, publisher);
    }
}
