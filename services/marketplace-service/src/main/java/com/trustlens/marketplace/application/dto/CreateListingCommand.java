package com.trustlens.marketplace.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateListingCommand(
    String externalId,
    UUID sellerId,
    String title,
    String description,
    String category,
    String brand,
    BigDecimal price,
    String currency,
    short condition,
    boolean shippingIncluded
) {
}
