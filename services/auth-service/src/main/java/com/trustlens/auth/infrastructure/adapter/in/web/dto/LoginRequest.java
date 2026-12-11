package com.trustlens.auth.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255)
    String email,

    @NotBlank(message = "Password is required")
    @Size(max = 72)
    String password

) {
    @Override
    public String toString() {
        return "LoginRequest[credentials=REDACTED]";
    }
}
