package com.trustlens.auth.application.dto;

import com.trustlens.auth.domain.model.Role;

public record CreateUserCommand(
    String email,
    String password,
    String firstName,
    String lastName,
    Role role
) {
    @Override
    public String toString() {
        return "CreateUserCommand[credentials=REDACTED]";
    }
}
