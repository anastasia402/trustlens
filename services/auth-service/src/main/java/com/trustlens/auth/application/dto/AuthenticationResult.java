package com.trustlens.auth.application.dto;

import com.trustlens.auth.domain.model.Role;

import java.util.UUID;

public record AuthenticationResult(
    String accessToken,
    String tokenType,
    long expiresIn,
    UUID userId,
    String email,
    String firstName,
    String lastName,
    Role role
) {
    @Override
    public String toString() {
        return "AuthenticationResult[userId=" + userId
            + ", role=" + role
            + ", accessToken=REDACTED]";
    }
}
