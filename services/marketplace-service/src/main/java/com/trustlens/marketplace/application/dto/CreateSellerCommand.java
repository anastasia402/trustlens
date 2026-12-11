package com.trustlens.marketplace.application.dto;

public record CreateSellerCommand(
    String externalId,
    String name
) {
}
