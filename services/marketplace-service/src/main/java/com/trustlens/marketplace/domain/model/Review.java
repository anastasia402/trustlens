package com.trustlens.marketplace.domain.model;

import java.time.Instant;
import java.util.UUID;

public record Review(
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
