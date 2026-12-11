package com.trustlens.marketplace.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateListingRequest(

    @NotBlank
    @Size(max = 255)
    String externalId,

    @NotNull
    UUID sellerId,

    @NotBlank
    @Size(max = 500)
    String title,

    @NotBlank
    @Size(max = 20000)
    String description,

    @NotBlank
    @Size(max = 255)
    String category,

    @Size(max = 255)
    String brand,

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 13, fraction = 2)
    BigDecimal price,

    @NotBlank
    @Pattern(regexp = "[A-Za-z]{3}")
    String currency,

    @Min(1)
    @Max(5)
    short condition,

    boolean shippingIncluded
) {
}
