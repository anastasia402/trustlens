package com.trustlens.risk.domain.model;

public record ConfidenceInterval(
    double lowerBound,
    double upperBound,
    double confidenceLevel
) {
}
