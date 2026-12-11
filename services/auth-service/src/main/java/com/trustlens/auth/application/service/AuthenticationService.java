package com.trustlens.auth.application.service;

import com.trustlens.auth.application.dto.AuthenticationResult;
import com.trustlens.auth.application.dto.LoginCommand;
import com.trustlens.auth.application.port.in.AuthenticationUseCase;
import com.trustlens.auth.application.port.out.PasswordHasher;
import com.trustlens.auth.application.port.out.TokenProvider;
import com.trustlens.auth.application.port.out.UserRepository;
import com.trustlens.auth.domain.exception.InvalidCredentialsException;
import com.trustlens.auth.domain.model.User;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public class AuthenticationService implements AuthenticationUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;

    private final String dummyPasswordHash;

    public AuthenticationService(
        UserRepository userRepository,
        PasswordHasher passwordHasher,
        TokenProvider tokenProvider
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;

        this.dummyPasswordHash = passwordHasher.hash(
            UUID.randomUUID().toString()
        );
    }

    @Override
    public AuthenticationResult authenticate(LoginCommand command) {
        validateCredentials(command);

        String email = command.email()
            .strip()
            .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
            .orElse(null);

        String passwordHash = user == null
            ? dummyPasswordHash
            : user.getPasswordHash();

        boolean passwordMatches = passwordHasher.matches(
            command.password(),
            passwordHash
        );

        if (user == null || !passwordMatches || !user.isEnabled()) {
            throw new InvalidCredentialsException();
        }

        String accessToken = tokenProvider.generateToken(user);

        return new AuthenticationResult(
            accessToken,
            "Bearer",
            tokenProvider.getExpirationSeconds(),
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getRole()
        );
    }

    private void validateCredentials(LoginCommand command) {
        if (command == null
            || command.email() == null
            || command.email().isBlank()
            || command.email().strip().length() > 255
            || command.password() == null
            || command.password().isBlank()
            || command.password()
            .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new InvalidCredentialsException();
        }
    }
}
