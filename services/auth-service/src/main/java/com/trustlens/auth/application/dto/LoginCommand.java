package com.trustlens.auth.application.dto;

public record LoginCommand(
    String email,
    String password
) {
    @Override
    public String toString() {
        return "LoginCommand[credentials=REDACTED]";
    }
}
