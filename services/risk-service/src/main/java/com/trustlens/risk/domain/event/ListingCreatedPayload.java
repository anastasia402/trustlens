package com.trustlens.risk.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ListingCreatedPayload(
    UUID id,
    String externalId,
    UUID sellerId,
    String title,
    String description,
    String category,
    String brand,
    BigDecimal price,
    String currency,
    short condition,
    boolean shippingIncluded,
    Instant createdAt
) {
}
