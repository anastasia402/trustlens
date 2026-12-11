package com.trustlens.auth.application.dto;

import com.trustlens.auth.domain.model.Role;
import com.trustlens.auth.domain.model.User;

import java.time.Instant;
import java.util.UUID;

public record UserResult(
    UUID id,
    String email,
    String firstName,
    String lastName,
    Role role,
    boolean enabled,
    Instant createdAt,
    Instant updatedAt
) {
    public static UserResult from(User user) {
        return new UserResult(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getRole(),
            user.isEnabled(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}
