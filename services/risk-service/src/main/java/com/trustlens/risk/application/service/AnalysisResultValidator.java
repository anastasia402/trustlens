package com.trustlens.risk.application.service;

import com.trustlens.risk.domain.event.AnalysisResultPayload;
import com.trustlens.risk.domain.model.AnalysisRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;

@Component
public class AnalysisResultValidator {

    public void validate(
        AnalysisResultPayload result,
        AnalysisRequest request
    ) {

        Objects.requireNonNull(result);

        if (!request.id().equals(result.analysisRequestId())
            || !request.entityId().equals(result.entityId())
            || !request.sellerId().equals(result.sellerId())
            || request.entityType() != result.entityType()) {

            throw new IllegalArgumentException(
                "Analysis result does not match request"
            );
        }

        if (result.riskScore() == null
            || result.riskScore().compareTo(BigDecimal.ZERO) < 0
            || result.riskScore().compareTo(
            BigDecimal.valueOf(100)
        ) > 0) {

            throw new IllegalArgumentException(
                "Risk score must be between 0 and 100"
            );
        }

        Objects.requireNonNull(
            result.riskLevel(),
            "Risk level is required"
        );

        requireText(result.details(), "details", Integer.MAX_VALUE);
        requireText(result.scoringMethod(), "scoringMethod", 100);
        requireText(result.modelVersion(), "modelVersion", 100);
        requireText(result.datasetVersion(), "datasetVersion", 150);

        if (result.statisticalMetrics() == null
            || result.statisticalMetrics().isEmpty()) {

            throw new IllegalArgumentException(
                "Statistical metrics are required"
            );
        }
    }

    private void requireText(
        String value,
        String field,
        int maxLength
    ) {

        if (value == null
            || value.isBlank()
            || value.length() > maxLength) {

            throw new IllegalArgumentException(
                "Invalid field: " + field
            );
        }
    }
}
