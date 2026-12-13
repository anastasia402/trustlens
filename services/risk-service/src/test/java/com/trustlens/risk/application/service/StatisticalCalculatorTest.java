package com.trustlens.risk.application.service;

import com.trustlens.risk.domain.model.ConfidenceInterval;
import org.junit.jupiter.api.Test;
import com.trustlens.risk.domain.service.StatisticalCalculator;

import static org.junit.jupiter.api.Assertions.*;

class StatisticalCalculatorTest {

    private static final double DELTA = 0.0001;

    @Test
    void shouldCalculateWilsonIntervalForBalancedSample() {
        ConfidenceInterval interval =
            StatisticalCalculator.wilsonInterval(50, 100)
                .orElseThrow();

        assertEquals(0.4038, interval.lowerBound(), DELTA);
        assertEquals(0.5962, interval.upperBound(), DELTA);
        assertEquals(0.95, interval.confidenceLevel(), DELTA);
    }

    @Test
    void shouldCalculateIntervalForZeroSuccesses() {
        ConfidenceInterval interval =
            StatisticalCalculator.wilsonInterval(0, 100)
                .orElseThrow();

        assertEquals(0.0, interval.lowerBound(), DELTA);
        assertEquals(0.0370, interval.upperBound(), DELTA);
    }

    @Test
    void shouldCalculateIntervalForAllSuccesses() {
        ConfidenceInterval interval =
            StatisticalCalculator.wilsonInterval(100, 100)
                .orElseThrow();

        assertEquals(0.9630, interval.lowerBound(), DELTA);
        assertEquals(1.0, interval.upperBound(), DELTA);
    }

    @Test
    void shouldReturnEmptyIntervalForEmptySample() {
        assertTrue(
            StatisticalCalculator.wilsonInterval(0, 0)
                .isEmpty()
        );
    }

    @Test
    void shouldRejectNegativeSuccessCount() {
        assertThrows(
            IllegalArgumentException.class,
            () -> StatisticalCalculator.wilsonInterval(-1, 100)
        );
    }

    @Test
    void shouldRejectNegativeSampleSize() {
        assertThrows(
            IllegalArgumentException.class,
            () -> StatisticalCalculator.wilsonInterval(0, -1)
        );
    }

    @Test
    void shouldRejectSuccessCountGreaterThanSampleSize() {
        assertThrows(
            IllegalArgumentException.class,
            () -> StatisticalCalculator.wilsonInterval(101, 100)
        );
    }

    @Test
    void shouldProduceNarrowerIntervalForLargerSample() {
        ConfidenceInterval small =
            StatisticalCalculator.wilsonInterval(5, 10)
                .orElseThrow();

        ConfidenceInterval large =
            StatisticalCalculator.wilsonInterval(500, 1000)
                .orElseThrow();

        double smallWidth =
            small.upperBound() - small.lowerBound();

        double largeWidth =
            large.upperBound() - large.lowerBound();

        assertTrue(largeWidth < smallWidth);
    }

    @Test
    void shouldKeepIntervalWithinProbabilityBounds() {
        for (int n = 1; n <= 100; n++) {
            for (int k = 0; k <= n; k++) {

                ConfidenceInterval interval =
                    StatisticalCalculator.wilsonInterval(k, n)
                        .orElseThrow();

                assertTrue(interval.lowerBound() >= 0.0);
                assertTrue(interval.upperBound() <= 1.0);
                assertTrue(
                    interval.lowerBound() <= interval.upperBound()
                );
            }
        }
    }
}
