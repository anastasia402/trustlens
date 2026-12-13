package com.trustlens.risk.application.service;

import com.trustlens.risk.application.port.out.MessageOutbox;
import com.trustlens.risk.domain.event.EventEnvelope;
import com.trustlens.risk.domain.event.HighRiskDetectedPayload;
import com.trustlens.risk.domain.model.AnalysisRequest;
import com.trustlens.risk.domain.model.RiskAssessment;
import com.trustlens.risk.domain.model.RiskLevel;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class HighRiskEventPublisher {

    private final MessageOutbox messageOutbox;

    public HighRiskEventPublisher(
        MessageOutbox messageOutbox
    ) {
        this.messageOutbox = messageOutbox;
    }

    public void publishIfHighRisk(
        AnalysisRequest request,
        RiskAssessment assessment
    ) {

        if (assessment.riskLevel() != RiskLevel.HIGH) {
            return;
        }

        HighRiskDetectedPayload payload =
            new HighRiskDetectedPayload(
                assessment.id(),
                request.id(),
                request.entityId(),
                request.sellerId(),
                request.entityType(),
                assessment.riskScore(),
                assessment.riskLevel(),
                assessment.details(),
                assessment.scoringMethod(),
                assessment.modelVersion(),
                assessment.datasetVersion(),
                assessment.statisticalMetrics()
            );

        EventEnvelope<HighRiskDetectedPayload> event =
            new EventEnvelope<>(
                UUID.randomUUID(),
                "HighRiskDetected",
                1,
                request.correlationId(),
                Instant.now(),
                payload
            );

        messageOutbox.enqueue(
            "KAFKA",
            "risk.events",
            event
        );
    }
}
