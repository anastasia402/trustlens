package com.trustlens.auth.infrastructure.security;

import com.trustlens.auth.domain.model.Role;
import com.trustlens.auth.domain.model.User;
import com.trustlens.auth.infrastructure.config.JwtConfig;
import com.trustlens.auth.infrastructure.config.JwtProperties;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private static JwtTokenProvider tokenProvider;
    private static JwtEncoder encoder;
    private static JwtDecoder decoder;

    @BeforeAll
    static void setUp() throws Exception {
        KeyPairGenerator generator =
            KeyPairGenerator.getInstance("RSA");

        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        RSAPublicKey publicKey =
            (RSAPublicKey) keyPair.getPublic();

        RSAPrivateKey privateKey =
            (RSAPrivateKey) keyPair.getPrivate();

        JwtProperties properties = new JwtProperties(
            "unused-private-key-path",
            "unused-public-key-path",
            "trustlens-auth",
            "trustlens-api",
            900
        );

        JwtConfig config = new JwtConfig();

        encoder = config.jwtEncoder(publicKey, privateKey);
        decoder = config.jwtDecoder(publicKey, properties);

        tokenProvider = new JwtTokenProvider(
            encoder,
            properties
        );
    }

    private User createUser() {
        Instant now = Instant.now();

        return new User(
            UUID.randomUUID(),
            "analyst@example.com",
            "test-password-hash",
            "Test",
            "Analyst",
            Role.ANALYST,
            true,
            now,
            now
        );
    }

    @Test
    void shouldGenerateValidToken() {
        String token = tokenProvider.generateToken(createUser());

        assertNotNull(token);
        assertEquals(3, token.split("\\.").length);
        assertDoesNotThrow(() -> decoder.decode(token));
    }

    @Test
    void shouldIncludeUserIdAsSubject() {
        User user = createUser();

        Jwt jwt = decoder.decode(
            tokenProvider.generateToken(user)
        );

        assertEquals(user.getId().toString(), jwt.getSubject());
    }

    @Test
    void shouldIncludeUserRole() {
        Jwt jwt = decoder.decode(
            tokenProvider.generateToken(createUser())
        );

        assertEquals("ANALYST", jwt.getClaimAsString("role"));
    }

    @Test
    void shouldIncludeCorrectIssuerAndAudience() {
        Jwt jwt = decoder.decode(
            tokenProvider.generateToken(createUser())
        );

        assertEquals(
            "trustlens-auth",
            jwt.getClaimAsString("iss")
        );

        assertTrue(
            jwt.getAudience().contains("trustlens-api")
        );
    }

    @Test
    void shouldExpireAfterConfiguredDuration() {
        Jwt jwt = decoder.decode(
            tokenProvider.generateToken(createUser())
        );

        assertEquals(
            jwt.getIssuedAt().plusSeconds(900),
            jwt.getExpiresAt()
        );

        assertEquals(900, tokenProvider.getExpirationSeconds());
    }

    @Test
    void shouldGenerateUniqueTokenIds() {
        User user = createUser();

        Jwt first = decoder.decode(
            tokenProvider.generateToken(user)
        );

        Jwt second = decoder.decode(
            tokenProvider.generateToken(user)
        );

        assertNotNull(first.getId());
        assertNotNull(second.getId());
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void shouldRejectExpiredToken() {
        String token = createSignedToken(
            "trustlens-auth",
            "trustlens-api",
            Instant.now().minusSeconds(120)
        );

        assertThrows(JwtException.class,
            () -> decoder.decode(token));
    }

    @Test
    void shouldRejectInvalidIssuer() {
        String token = createSignedToken(
            "unknown-issuer",
            "trustlens-api",
            Instant.now().plusSeconds(900)
        );

        assertThrows(JwtException.class,
            () -> decoder.decode(token));
    }

    @Test
    void shouldRejectInvalidAudience() {
        String token = createSignedToken(
            "trustlens-auth",
            "unknown-api",
            Instant.now().plusSeconds(900)
        );

        assertThrows(JwtException.class,
            () -> decoder.decode(token));
    }

    @Test
    void shouldRejectTamperedToken() {
        String token = tokenProvider.generateToken(createUser());

        String[] parts = token.split("\\.");

        String signature = parts[2];

        char replacement =
            signature.charAt(0) == 'A' ? 'B' : 'A';

        parts[2] = replacement + signature.substring(1);

        String tamperedToken = String.join(".", parts);

        assertThrows(JwtException.class,
            () -> decoder.decode(tamperedToken));
    }

    @Test
    void shouldNotIncludeSensitiveUserData() {
        Jwt jwt = decoder.decode(
            tokenProvider.generateToken(createUser())
        );

        assertFalse(jwt.getClaims().containsKey("password"));
        assertFalse(jwt.getClaims().containsKey("passwordHash"));
        assertFalse(jwt.getClaims().containsKey("email"));
        assertFalse(jwt.getClaims().containsKey("firstName"));
        assertFalse(jwt.getClaims().containsKey("lastName"));
    }

    private String createSignedToken(
        String issuer,
        String audience,
        Instant expiration
    ) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(UUID.randomUUID().toString())
            .audience(List.of(audience))
            .issuedAt(Instant.now().minusSeconds(300))
            .expiresAt(expiration)
            .claim("role", "ANALYST")
            .build();

        JwsHeader header = JwsHeader
            .with(SignatureAlgorithm.RS256)
            .build();

        return encoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
