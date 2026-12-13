package com.trustlens.risk.application.service;

import com.trustlens.risk.application.port.out.AnalysisRequestRepository;
import com.trustlens.risk.application.port.out.ProcessedEventRepository;
import com.trustlens.risk.application.port.out.RiskAssessmentRepository;
import com.trustlens.risk.domain.event.AnalysisResultPayload;
import com.trustlens.risk.domain.event.EventEnvelope;
import com.trustlens.risk.domain.model.AnalysisRequest;
import com.trustlens.risk.domain.model.RiskAssessment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Service
public class AnalysisResultService {

    private static final Logger log =
        LoggerFactory.getLogger(AnalysisResultService.class);

    private final ProcessedEventRepository processedEvents;
    private final AnalysisRequestRepository analysisRequests;
    private final RiskAssessmentRepository riskAssessments;
    private final AnalysisResultValidator validator;
    private final HighRiskEventPublisher highRiskEventPublisher;

    public AnalysisResultService(
        ProcessedEventRepository processedEvents,
        AnalysisRequestRepository analysisRequests,
        RiskAssessmentRepository riskAssessments,
        AnalysisResultValidator validator,
        HighRiskEventPublisher highRiskEventPublisher
    ) {
        this.processedEvents = processedEvents;
        this.analysisRequests = analysisRequests;
        this.riskAssessments = riskAssessments;
        this.validator = validator;
        this.highRiskEventPublisher = highRiskEventPublisher;
    }

    @Transactional
    public void handleResult(
        EventEnvelope<AnalysisResultPayload> event
    ) {

        if (!processedEvents.register(
            event.eventId(),
            event.eventType()
        )) {

            log.info(
                "Duplicate analysis event ignored: {}",
                event.eventId()
            );

            return;
        }

        AnalysisResultPayload result = event.payload();

        AnalysisRequest request = analysisRequests
            .findById(result.analysisRequestId())
            .orElseThrow(() -> new IllegalArgumentException(
                "Analysis request not found: "
                    + result.analysisRequestId()
            ));

        validator.validate(result, request);

        if (!request.correlationId().equals(event.correlationId())) {
            throw new IllegalArgumentException(
                "Correlation ID does not match request"
            );
        }

        if (!analysisRequests.markCompleted(request.id())) {

            log.info(
                "Analysis request is no longer pending: {}",
                request.id()
            );

            return;
        }

        RiskAssessment assessment = new RiskAssessment(
            UUID.randomUUID(),
            request.id(),
            result.riskScore().setScale(
                2, RoundingMode.HALF_UP
            ),
            result.riskLevel(),
            result.details(),
            result.modelVersion(),
            result.scoringMethod(),
            result.datasetVersion(),
            result.statisticalMetrics(),
            Instant.now()
        );

        riskAssessments.save(assessment);
        highRiskEventPublisher.publishIfHighRisk(request, assessment);

        log.info(
            "Analysis completed: requestId={}, entityType={}, model={}",
            request.id(),
            request.entityType(),
            result.modelVersion()
        );
    }
}
