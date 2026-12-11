package com.trustlens.auth.infrastructure.adapter.in.web.dto;

import com.trustlens.auth.domain.model.Role;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(
    @NotNull Role role
) {
}
