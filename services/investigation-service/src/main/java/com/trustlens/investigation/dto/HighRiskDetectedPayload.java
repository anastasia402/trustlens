package com.trustlens.investigation.dto;

import com.trustlens.investigation.entity.EntityType;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record HighRiskDetectedPayload(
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
    Map<String, Object> statisticalMetrics
) {
}
