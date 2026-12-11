package com.trustlens.auth.infrastructure.security;

import com.trustlens.auth.application.port.out.TokenProvider;
import com.trustlens.auth.domain.model.User;
import com.trustlens.auth.infrastructure.config.JwtProperties;

import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class JwtTokenProvider implements TokenProvider {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    public JwtTokenProvider(
        JwtEncoder jwtEncoder,
        JwtProperties jwtProperties
    ) {
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
    }

    @Override
    public String generateToken(User user) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(jwtProperties.issuer())
            .subject(user.getId().toString())
            .audience(List.of(jwtProperties.audience()))
            .issuedAt(now)
            .expiresAt(
                now.plusSeconds(getExpirationSeconds())
            )
            .id(UUID.randomUUID().toString())
            .claim("role", user.getRole().name())
            .build();

        JwsHeader header = JwsHeader
            .with(SignatureAlgorithm.RS256)
            .build();

        return jwtEncoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    @Override
    public long getExpirationSeconds() {
        return jwtProperties.expirationSeconds();
    }
}
