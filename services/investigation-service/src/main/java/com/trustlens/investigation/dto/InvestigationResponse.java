package com.trustlens.investigation.dto;

import com.trustlens.investigation.entity.EntityType;
import com.trustlens.investigation.entity.Investigation;
import com.trustlens.investigation.entity.InvestigationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record InvestigationResponse(
    UUID id,
    UUID assessmentId,
    UUID analysisRequestId,
    UUID entityId,
    UUID sellerId,
    EntityType entityType,
    BigDecimal riskScore,
    String riskLevel,
    String details,
    String scoringMethod,
    String modelVersion,
    String datasetVersion,
    Map<String, Object> statisticalMetrics,
    InvestigationStatus status,
    UUID assignedAnalystId,
    String decisionReason,
    Instant createdAt,
    Instant updatedAt,
    Instant resolvedAt
) {

    public static InvestigationResponse from(
        Investigation investigation
    ) {
        return new InvestigationResponse(
            investigation.getId(),
            investigation.getAssessmentId(),
            investigation.getAnalysisRequestId(),
            investigation.getEntityId(),
            investigation.getSellerId(),
            investigation.getEntityType(),
            investigation.getRiskScore(),
            investigation.getRiskLevel(),
            investigation.getDetails(),
            investigation.getScoringMethod(),
            investigation.getModelVersion(),
            investigation.getDatasetVersion(),
            investigation.getStatisticalMetrics(),
            investigation.getStatus(),
            investigation.getAssignedAnalystId(),
            investigation.getDecisionReason(),
            investigation.getCreatedAt(),
            investigation.getUpdatedAt(),
            investigation.getResolvedAt()
        );
    }
}
