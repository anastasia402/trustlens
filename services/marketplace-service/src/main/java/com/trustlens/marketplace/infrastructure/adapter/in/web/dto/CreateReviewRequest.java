package com.trustlens.marketplace.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.*;

import java.util.UUID;

public record CreateReviewRequest(

    @NotBlank
    @Size(max = 255)
    String externalId,

    @NotNull
    UUID sellerId,

    UUID listingId,

    @NotBlank
    @Size(max = 255)
    String reviewerId,

    @Min(1)
    @Max(5)
    short rating,

    @NotBlank
    @Size(max = 20000)
    String text
) {
}
