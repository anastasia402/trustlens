package com.trustlens.auth.infrastructure.adapter.in.web.dto;

import com.trustlens.auth.application.dto.AuthenticationResult;
import com.trustlens.auth.domain.model.Role;

import java.util.UUID;

public record LoginResponse(
    String accessToken,
    String tokenType,
    long expiresIn,
    UUID userId,
    String email,
    String firstName,
    String lastName,
    Role role
) {

    public static LoginResponse from(AuthenticationResult result) {
        return new LoginResponse(
            result.accessToken(),
            result.tokenType(),
            result.expiresIn(),
            result.userId(),
            result.email(),
            result.firstName(),
            result.lastName(),
            result.role()
        );
    }

    @Override
    public String toString() {
        return "LoginResponse[userId=" + userId
            + ", role=" + role
            + ", accessToken=REDACTED]";
    }
}
