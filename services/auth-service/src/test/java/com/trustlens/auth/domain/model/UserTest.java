package com.trustlens.auth.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        Instant now = Instant.now();

        user = new User(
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
    void shouldCreateUserWithValidData() {
        assertNotNull(user.getId());
        assertEquals("analyst@example.com", user.getEmail());
        assertEquals(Role.ANALYST, user.getRole());
        assertTrue(user.isEnabled());
    }

    @Test
    void shouldDeactivateUser() {
        user.deactivate();

        assertFalse(user.isEnabled());
    }

    @Test
    void shouldActivateDisabledUser() {
        user.deactivate();

        user.activate();

        assertTrue(user.isEnabled());
    }

    @Test
    void shouldChangeUserRole() {
        user.changeRole(Role.ADMIN);

        assertEquals(Role.ADMIN, user.getRole());
    }

    @Test
    void shouldRejectNullRole() {
        assertThrows(
            NullPointerException.class,
            () -> user.changeRole(null)
        );
    }

    @Test
    void shouldChangePasswordHash() {
        user.changePassword("new-password-hash");

        assertEquals(
            "new-password-hash",
            user.getPasswordHash()
        );
    }

    @Test
    void shouldRejectBlankPasswordHash() {
        assertThrows(
            IllegalArgumentException.class,
            () -> user.changePassword(" ")
        );
    }

    @Test
    void shouldRejectBlankEmail() {
        Instant now = Instant.now();

        assertThrows(
            IllegalArgumentException.class,
            () -> new User(
                UUID.randomUUID(),
                "",
                "test-password-hash",
                "Test",
                "Analyst",
                Role.ANALYST,
                true,
                now,
                now
            )
        );
    }
}
