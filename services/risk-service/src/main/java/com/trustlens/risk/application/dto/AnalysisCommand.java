package com.trustlens.risk.application.dto;

import com.trustlens.risk.domain.model.EntityType;

import java.time.Instant;
import java.util.UUID;

public record AnalysisCommand<T>(
    UUID commandId,
    UUID analysisRequestId,
    UUID correlationId,
    int schemaVersion,
    EntityType entityType,
    Instant timestamp,
    T payload
) {
}
