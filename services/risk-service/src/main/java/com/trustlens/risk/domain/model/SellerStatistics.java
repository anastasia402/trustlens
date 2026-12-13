package com.trustlens.risk.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SellerStatistics(
    UUID sellerId,
    EntityType entityType,
    String modelVersion,
    String datasetVersion,
    String scoringMethod,

    long sampleSize,

    BigDecimal meanScore,
    BigDecimal medianScore,
    BigDecimal standardDeviation,
    BigDecimal variance,

    BigDecimal minScore,
    BigDecimal maxScore,
    BigDecimal percentile95,

    long lowRiskCount,
    long mediumRiskCount,
    long highRiskCount,

    BigDecimal highRiskProportion,

    Instant firstAnalysisAt,
    Instant lastAnalysisAt
) {
}
