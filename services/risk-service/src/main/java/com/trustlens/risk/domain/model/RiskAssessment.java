package com.trustlens.risk.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record RiskAssessment(
    UUID id,
    UUID analysisRequestId,
    BigDecimal riskScore,
    RiskLevel riskLevel,
    String details,
    String modelVersion,
    String scoringMethod,
    String datasetVersion,
    Map<String, Object> statisticalMetrics,
    Instant createdAt
) {
}
