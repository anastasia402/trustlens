package com.trustlens.risk.application.service;

import com.trustlens.risk.domain.event.AnalysisResultPayload;
import com.trustlens.risk.domain.model.AnalysisRequest;
import com.trustlens.risk.domain.model.AnalysisStatus;
import com.trustlens.risk.domain.model.EntityType;
import com.trustlens.risk.domain.model.RiskLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AnalysisResultValidatorTest {

    private AnalysisResultValidator validator;
    private AnalysisRequest request;

    @BeforeEach
    void setUp() {
        validator = new AnalysisResultValidator();

        request = new AnalysisRequest(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            EntityType.LISTING,
            AnalysisStatus.PENDING,
            UUID.randomUUID(),
            Instant.now(),
            null
        );
    }

    @Test
    void shouldAcceptValidResult() {
        assertDoesNotThrow(
            () -> validator.validate(
                result(
                    request.id(),
                    request.sellerId(),
                    new BigDecimal("95.00"),
                    Map.of("referenceSampleSize", 1000)
                ),
                request
            )
        );
    }

    @Test
    void shouldRejectNegativeScore() {
        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(
                result(
                    request.id(),
                    request.sellerId(),
                    new BigDecimal("-1"),
                    Map.of("referenceSampleSize", 1000)
                ),
                request
            )
        );
    }

    @Test
    void shouldRejectScoreAboveMaximum() {
        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(
                result(
                    request.id(),
                    request.sellerId(),
                    new BigDecimal("101"),
                    Map.of("referenceSampleSize", 1000)
                ),
                request
            )
        );
    }

    @Test
    void shouldRejectMismatchedRequestId() {
        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(
                result(
                    UUID.randomUUID(),
                    request.sellerId(),
                    new BigDecimal("95"),
                    Map.of("referenceSampleSize", 1000)
                ),
                request
            )
        );
    }

    @Test
    void shouldRejectMismatchedSellerId() {
        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(
                result(
                    request.id(),
                    UUID.randomUUID(),
                    new BigDecimal("95"),
                    Map.of("referenceSampleSize", 1000)
                ),
                request
            )
        );
    }

    @Test
    void shouldRejectMissingStatisticalMetrics() {
        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(
                result(
                    request.id(),
                    request.sellerId(),
                    new BigDecimal("95"),
                    Map.of()
                ),
                request
            )
        );
    }

    private AnalysisResultPayload result(
        UUID requestId,
        UUID sellerId,
        BigDecimal score,
        Map<String, Object> metrics
    ) {
        return new AnalysisResultPayload(
            requestId,
            request.entityId(),
            sellerId,
            EntityType.LISTING,
            score,
            RiskLevel.HIGH,
            "Synthetic test fixture",
            "RESIDUAL_PERCENTILE",
            "test-model-v1",
            "synthetic-test-dataset",
            metrics
        );
    }
}
