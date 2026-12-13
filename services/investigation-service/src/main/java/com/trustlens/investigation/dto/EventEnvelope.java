package com.trustlens.investigation.dto;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
    UUID eventId,
    String eventType,
    int schemaVersion,
    UUID correlationId,
    Instant timestamp,
    T payload
) {
}
