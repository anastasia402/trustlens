package com.trustlens.auth.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Validated
@ConfigurationProperties(prefix = "trustlens.security.jwt")
public record JwtProperties(

    @NotBlank
    String privateKeyPath,

    @NotBlank
    String publicKeyPath,

    @NotBlank
    String issuer,

    @NotBlank
    String audience,

    @Positive
    long expirationSeconds

) {
}
