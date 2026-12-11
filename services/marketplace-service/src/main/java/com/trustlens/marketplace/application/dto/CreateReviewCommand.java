package com.trustlens.marketplace.application.dto;

import java.util.UUID;

public record CreateReviewCommand(
    String externalId,
    UUID sellerId,
    UUID listingId,
    String reviewerId,
    short rating,
    String text
) {
}
