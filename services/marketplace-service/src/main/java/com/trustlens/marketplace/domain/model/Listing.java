package com.trustlens.marketplace.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Listing(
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
