package com.trustlens.risk.domain.service;

import com.trustlens.risk.domain.model.ConfidenceInterval;

import java.util.Optional;

public final class StatisticalCalculator {

    private static final double Z_95 = 1.959963984540054;

    private StatisticalCalculator() {
    }

    public static Optional<ConfidenceInterval> wilsonInterval(
        long successes,
        long sampleSize
    ) {

        if (sampleSize < 0
            || successes < 0
            || successes > sampleSize) {

            throw new IllegalArgumentException(
                "Invalid statistical sample"
            );
        }

        if (sampleSize == 0) {
            return Optional.empty();
        }

        double n = sampleSize;
        double p = (double) successes / n;

        double zSquared = Z_95 * Z_95;

        double denominator =
            1.0 + zSquared / n;

        double center =
            (p + zSquared / (2.0 * n))
                / denominator;

        double margin =
            Z_95 * Math.sqrt(
                p * (1.0 - p) / n
                    + zSquared / (4.0 * n * n)
            ) / denominator;

        return Optional.of(
            new ConfidenceInterval(
                Math.max(0.0, center - margin),
                Math.min(1.0, center + margin),
                0.95
            )
        );
    }
}
