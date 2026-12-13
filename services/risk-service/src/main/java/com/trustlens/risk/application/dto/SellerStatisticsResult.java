package com.trustlens.risk.application.dto;

import com.trustlens.risk.domain.model.ConfidenceInterval;
import com.trustlens.risk.domain.model.SellerStatistics;

public record SellerStatisticsResult(
    SellerStatistics statistics,
    ConfidenceInterval highRiskConfidenceInterval
) {
}
