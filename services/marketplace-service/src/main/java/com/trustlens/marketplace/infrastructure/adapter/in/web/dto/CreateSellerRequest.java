package com.trustlens.marketplace.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.*;

public record CreateSellerRequest(

    @NotBlank
    @Size(max = 255)
    String externalId,

    @NotBlank
    @Size(max = 255)
    String name
) {
}
