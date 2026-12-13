package com.trustlens.risk.domain.event;

import com.trustlens.risk.domain.model.EntityType;
import com.trustlens.risk.domain.model.RiskLevel;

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
    RiskLevel riskLevel,
    String details,
    String scoringMethod,
    String modelVersion,
    String datasetVersion,
    Map<String, Object> statisticalMetrics
) {
}
