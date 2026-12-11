package com.trustlens.marketplace.domain.model;

import java.time.Instant;
import java.util.UUID;

public record Seller(
    UUID id,
    String externalId,
    String name,
    SellerStatus status,
    Instant createdAt
) {
}
