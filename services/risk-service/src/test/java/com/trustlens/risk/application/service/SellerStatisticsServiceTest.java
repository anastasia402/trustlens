package com.trustlens.risk.application.service;

import com.trustlens.risk.application.dto.SellerStatisticsResult;
import com.trustlens.risk.application.port.out.SellerStatisticsRepository;
import com.trustlens.risk.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SellerStatisticsServiceTest {

    private SellerStatisticsRepository repository;
    private SellerStatisticsService service;
    private UUID sellerId;

    @BeforeEach
    void setUp() {
        repository = mock(SellerStatisticsRepository.class);
        service = new SellerStatisticsService(repository);
        sellerId = UUID.randomUUID();
    }

    @Test
    void shouldReturnEmptyStatisticsForUnknownSeller() {
        when(repository.findBySellerId(sellerId))
            .thenReturn(List.of());

        assertTrue(
            service.getStatistics(sellerId).isEmpty()
        );
    }

    @Test
    void shouldCalculateConfidenceInterval() {
        SellerStatistics statistics =
            statistics(EntityType.LISTING, "model-v1");

        when(repository.findBySellerId(sellerId))
            .thenReturn(List.of(statistics));

        List<SellerStatisticsResult> results =
            service.getStatistics(sellerId);

        assertEquals(1, results.size());

        SellerStatisticsResult result = results.getFirst();

        assertEquals(statistics, result.statistics());

        ConfidenceInterval interval =
            result.highRiskConfidenceInterval();

        assertNotNull(interval);

        assertEquals(0.4038, interval.lowerBound(), 0.0001);
        assertEquals(0.5962, interval.upperBound(), 0.0001);
    }

    @Test
    void shouldKeepListingAndReviewStatisticsSeparate() {
        SellerStatistics listing =
            statistics(EntityType.LISTING, "model-v1");

        SellerStatistics review =
            statistics(EntityType.REVIEW, "model-v2");

        when(repository.findBySellerId(sellerId))
            .thenReturn(List.of(listing, review));

        List<SellerStatisticsResult> results =
            service.getStatistics(sellerId);

        assertEquals(2, results.size());

        assertEquals(
            EntityType.LISTING,
            results.get(0).statistics().entityType()
        );

        assertEquals(
            EntityType.REVIEW,
            results.get(1).statistics().entityType()
        );
    }

    @Test
    void shouldKeepDifferentModelVersionsSeparate() {
        SellerStatistics first =
            statistics(EntityType.LISTING, "model-v1");

        SellerStatistics second =
            statistics(EntityType.LISTING, "model-v2");

        when(repository.findBySellerId(sellerId))
            .thenReturn(List.of(first, second));

        List<SellerStatisticsResult> results =
            service.getStatistics(sellerId);

        assertEquals(2, results.size());

        assertEquals(
            "model-v1",
            results.get(0).statistics().modelVersion()
        );

        assertEquals(
            "model-v2",
            results.get(1).statistics().modelVersion()
        );
    }

    private SellerStatistics statistics(
        EntityType entityType,
        String modelVersion
    ) {
        return new SellerStatistics(
            sellerId,
            entityType,
            modelVersion,
            "synthetic-test-dataset",
            "TEST_SCORING_METHOD",
            100L,
            new BigDecimal("50.00"),
            new BigDecimal("50.00"),
            new BigDecimal("25.00"),
            new BigDecimal("625.00"),
            new BigDecimal("10.00"),
            new BigDecimal("95.00"),
            new BigDecimal("95.00"),
            25L,
            25L,
            50L,
            new BigDecimal("0.50"),
            Instant.now(),
            Instant.now()
        );
    }
}
