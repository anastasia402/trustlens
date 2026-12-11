package com.trustlens.marketplace.infrastructure.security;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "trustlens.security.jwt")
public record JwtProperties(
    String publicKeyPath,
    String issuer,
    String audience
) {
}
