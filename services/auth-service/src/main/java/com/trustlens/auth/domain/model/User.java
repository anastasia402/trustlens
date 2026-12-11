package com.trustlens.auth.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class User {

    private final UUID id;
    private final String email;
    private String passwordHash;
    private String firstName;
    private String lastName;
    private Role role;
    private boolean enabled;
    private final Instant createdAt;
    private Instant updatedAt;

    public User(
        UUID id,
        String email,
        String passwordHash,
        String firstName,
        String lastName,
        Role role,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.email = requireNonBlank(email, "Email");
        this.passwordHash = requireNonBlank(passwordHash, "Password hash");
        this.firstName = requireNonBlank(firstName, "First name");
        this.lastName = requireNonBlank(lastName, "Last name");
        this.role = Objects.requireNonNull(role);
        this.enabled = enabled;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public void activate() {
        this.enabled = true;
        this.updatedAt = Instant.now();
    }

    public void deactivate() {
        this.enabled = false;
        this.updatedAt = Instant.now();
    }

    public void changeRole(Role role) {
        this.role = Objects.requireNonNull(role);
        this.updatedAt = Instant.now();
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = requireNonBlank(passwordHash, "Password hash");
        this.updatedAt = Instant.now();
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Role getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
