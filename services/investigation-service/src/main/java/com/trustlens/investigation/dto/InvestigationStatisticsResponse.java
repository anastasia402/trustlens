package com.trustlens.investigation.dto;

public record InvestigationStatisticsResponse(
    long total,
    long open,
    long inProgress,
    long confirmed,
    long dismissed,
    long resolved,
    Double resolutionRate,
    Double confirmationRate
) {
}
