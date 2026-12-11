package com.trustlens.auth.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(
    @NotNull Boolean enabled
) {
}
