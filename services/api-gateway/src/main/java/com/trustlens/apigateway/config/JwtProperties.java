package com.trustlens.apigateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "trustlens.security.jwt")
public record JwtProperties(
    String publicKeyPath,
    String issuer,
    String audience
) {
}
