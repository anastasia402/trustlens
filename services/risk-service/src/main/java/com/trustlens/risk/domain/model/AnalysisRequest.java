package com.trustlens.risk.domain.model;

import java.time.Instant;
import java.util.UUID;

public record AnalysisRequest(
    UUID id,
    UUID entityId,
    UUID sellerId,
    EntityType entityType,
    AnalysisStatus status,
    UUID correlationId,
    Instant createdAt,
    Instant completedAt
) {

    public static AnalysisRequest create(
        UUID entityId,
        UUID sellerId,
        EntityType entityType,
        UUID correlationId
    ) {
        return new AnalysisRequest(
            UUID.randomUUID(),
            entityId,
            sellerId,
            entityType,
            AnalysisStatus.PENDING,
            correlationId,
            Instant.now(),
            null
        );
    }
}
