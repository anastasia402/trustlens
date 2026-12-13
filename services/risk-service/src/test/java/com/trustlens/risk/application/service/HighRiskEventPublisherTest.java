package com.trustlens.risk.application.service;

import com.trustlens.risk.application.port.out.MessageOutbox;
import com.trustlens.risk.domain.event.EventEnvelope;
import com.trustlens.risk.domain.event.HighRiskDetectedPayload;
import com.trustlens.risk.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HighRiskEventPublisherTest {

    private MessageOutbox outbox;
    private HighRiskEventPublisher publisher;
    private AnalysisRequest request;

    @BeforeEach
    void setUp() {
        outbox = mock(MessageOutbox.class);
        publisher = new HighRiskEventPublisher(outbox);

        request = new AnalysisRequest(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            EntityType.LISTING,
            AnalysisStatus.COMPLETED,
            UUID.randomUUID(),
            Instant.now(),
            Instant.now()
        );
    }

    @Test
    void shouldPublishEventForHighRiskAssessment() {
        RiskAssessment assessment =
            assessment(RiskLevel.HIGH, "98.00");

        publisher.publishIfHighRisk(request, assessment);

        ArgumentCaptor<Object> captor =
            ArgumentCaptor.forClass(Object.class);

        verify(outbox).enqueue(
            eq("KAFKA"),
            eq("risk.events"),
            captor.capture()
        );

        EventEnvelope<?> event =
            assertInstanceOf(
                EventEnvelope.class,
                captor.getValue()
            );

        assertEquals("HighRiskDetected", event.eventType());
        assertEquals(request.correlationId(), event.correlationId());
        assertEquals(1, event.schemaVersion());

        HighRiskDetectedPayload payload =
            assertInstanceOf(
                HighRiskDetectedPayload.class,
                event.payload()
            );

        assertEquals(assessment.id(), payload.assessmentId());
        assertEquals(request.sellerId(), payload.sellerId());
        assertEquals(request.entityId(), payload.entityId());
        assertEquals(RiskLevel.HIGH, payload.riskLevel());
        assertEquals(assessment.riskScore(), payload.riskScore());
        assertEquals(
            assessment.statisticalMetrics(),
            payload.statisticalMetrics()
        );
    }

    @Test
    void shouldNotPublishEventForLowRiskAssessment() {
        publisher.publishIfHighRisk(
            request,
            assessment(RiskLevel.LOW, "10.00")
        );

        verifyNoInteractions(outbox);
    }

    @Test
    void shouldNotPublishEventForMediumRiskAssessment() {
        publisher.publishIfHighRisk(
            request,
            assessment(RiskLevel.MEDIUM, "50.00")
        );

        verifyNoInteractions(outbox);
    }

    private RiskAssessment assessment(
        RiskLevel level,
        String score
    ) {
        return new RiskAssessment(
            UUID.randomUUID(),
            request.id(),
            new BigDecimal(score),
            level,
            "Synthetic test fixture",
            "test-model-v1",
            "RESIDUAL_PERCENTILE",
            "synthetic-test-dataset",
            Map.of("referenceSampleSize", 1000),
            Instant.now()
        );
    }
}
