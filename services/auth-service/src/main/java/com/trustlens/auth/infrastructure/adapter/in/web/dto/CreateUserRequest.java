package com.trustlens.auth.infrastructure.adapter.in.web.dto;

import com.trustlens.auth.domain.model.Role;
import jakarta.validation.constraints.*;

public record CreateUserRequest(

    @NotBlank @Email @Size(max = 255)
    String email,

    @NotBlank @Size(min = 12, max = 72)
    String password,

    @NotBlank @Size(max = 100)
    String firstName,

    @NotBlank @Size(max = 100)
    String lastName,

    @NotNull
    Role role

) {
    @Override
    public String toString() {
        return "CreateUserRequest[credentials=REDACTED]";
    }
}
