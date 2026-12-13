package com.trustlens.risk.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ReviewCreatedPayload(
    UUID id,
    String externalId,
    UUID sellerId,
    UUID listingId,
    String reviewerId,
    short rating,
    String text,
    Instant createdAt
) {
}
