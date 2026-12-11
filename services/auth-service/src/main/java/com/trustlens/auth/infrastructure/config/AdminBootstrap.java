package com.trustlens.auth.infrastructure.config;

import com.trustlens.auth.application.port.out.PasswordHasher;
import com.trustlens.auth.application.port.out.UserRepository;
import com.trustlens.auth.domain.model.Role;
import com.trustlens.auth.domain.model.User;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Component
@ConditionalOnProperty(
    prefix = "trustlens.bootstrap.admin",
    name = "enabled",
    havingValue = "true"
)
public class AdminBootstrap implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    @Value("${trustlens.bootstrap.admin.email}")
    private String email;

    @Value("${trustlens.bootstrap.admin.password}")
    private String password;

    @Value("${trustlens.bootstrap.admin.first-name}")
    private String firstName;

    @Value("${trustlens.bootstrap.admin.last-name}")
    private String lastName;

    public AdminBootstrap(
        UserRepository userRepository,
        PasswordHasher passwordHasher
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public void run(ApplicationArguments args) {
        String normalizedEmail = email.strip()
            .toLowerCase(Locale.ROOT);

        if (normalizedEmail.isBlank()) {
            throw new IllegalStateException(
                "Admin email is required"
            );
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            return;
        }

        if (password.length() < 12
            || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                "Invalid bootstrap admin password"
            );
        }

        Instant now = Instant.now();

        User admin = new User(
            UUID.randomUUID(),
            normalizedEmail,
            passwordHasher.hash(password),
            firstName,
            lastName,
            Role.ADMIN,
            true,
            now,
            now
        );

        userRepository.save(admin);
    }
}
