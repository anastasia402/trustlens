package com.trustlens.auth.infrastructure.security;

import com.trustlens.auth.infrastructure.config.PasswordConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BCryptPasswordHasherTest {

    private BCryptPasswordHasher passwordHasher;

    @BeforeEach
    void setUp() {
        PasswordConfig config = new PasswordConfig();

        passwordHasher = new BCryptPasswordHasher(
            config.passwordEncoder()
        );
    }

    @Test
    void shouldHashPassword() {
        String password = "TrustLens123!";

        String hash = passwordHasher.hash(password);

        assertNotNull(hash);
        assertNotEquals(password, hash);
        assertTrue(hash.startsWith("$2a$12$"));
    }

    @Test
    void shouldMatchCorrectPassword() {
        String password = "TrustLens123!";
        String hash = passwordHasher.hash(password);

        assertTrue(passwordHasher.matches(password, hash));
    }

    @Test
    void shouldRejectIncorrectPassword() {
        String hash = passwordHasher.hash("TrustLens123!");

        assertFalse(
            passwordHasher.matches("WrongPassword!", hash)
        );
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        String password = "TrustLens123!";

        String firstHash = passwordHasher.hash(password);
        String secondHash = passwordHasher.hash(password);

        assertNotEquals(firstHash, secondHash);
        assertTrue(passwordHasher.matches(password, firstHash));
        assertTrue(passwordHasher.matches(password, secondHash));
    }
}
