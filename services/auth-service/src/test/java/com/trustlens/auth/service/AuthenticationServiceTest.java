package com.trustlens.auth.application.service;

import com.trustlens.auth.application.dto.AuthenticationResult;
import com.trustlens.auth.application.dto.LoginCommand;
import com.trustlens.auth.application.port.out.PasswordHasher;
import com.trustlens.auth.application.port.out.TokenProvider;
import com.trustlens.auth.application.port.out.UserRepository;
import com.trustlens.auth.domain.exception.InvalidCredentialsException;
import com.trustlens.auth.domain.model.Role;
import com.trustlens.auth.domain.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AuthenticationServiceTest {

    private UserRepository userRepository;
    private PasswordHasher passwordHasher;
    private TokenProvider tokenProvider;

    private AuthenticationService authenticationService;
    private User user;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordHasher = mock(PasswordHasher.class);
        tokenProvider = mock(TokenProvider.class);

        when(passwordHasher.hash(anyString()))
            .thenReturn("dummy-password-hash");

        authenticationService = new AuthenticationService(
            userRepository,
            passwordHasher,
            tokenProvider
        );

        Instant now = Instant.now();

        user = new User(
            UUID.randomUUID(),
            "analyst@example.com",
            "stored-password-hash",
            "Test",
            "Analyst",
            Role.ANALYST,
            true,
            now,
            now
        );
    }

    @Test
    void shouldAuthenticateValidCredentials() {
        when(userRepository.findByEmail(user.getEmail()))
            .thenReturn(Optional.of(user));

        when(passwordHasher.matches(
            "CorrectPassword!",
            user.getPasswordHash()
        )).thenReturn(true);

        when(tokenProvider.generateToken(user))
            .thenReturn("generated-jwt");

        when(tokenProvider.getExpirationSeconds())
            .thenReturn(900L);

        AuthenticationResult result =
            authenticationService.authenticate(
                new LoginCommand(
                    user.getEmail(),
                    "CorrectPassword!"
                )
            );

        assertEquals("generated-jwt", result.accessToken());
        assertEquals("Bearer", result.tokenType());
        assertEquals(900L, result.expiresIn());
        assertEquals(user.getId(), result.userId());
        assertEquals(user.getEmail(), result.email());
        assertEquals(user.getFirstName(), result.firstName());
        assertEquals(user.getLastName(), result.lastName());
        assertEquals(Role.ANALYST, result.role());

        verify(tokenProvider).generateToken(user);
    }

    @Test
    void shouldRejectUnknownEmail() {
        when(userRepository.findByEmail("unknown@example.com"))
            .thenReturn(Optional.empty());

        assertThrows(
            InvalidCredentialsException.class,
            () -> authenticationService.authenticate(
                new LoginCommand(
                    "unknown@example.com",
                    "SomePassword!"
                )
            )
        );

        verify(passwordHasher).matches(
            "SomePassword!",
            "dummy-password-hash"
        );

        verifyNoInteractions(tokenProvider);
    }

    @Test
    void shouldRejectIncorrectPassword() {
        when(userRepository.findByEmail(user.getEmail()))
            .thenReturn(Optional.of(user));

        when(passwordHasher.matches(
            "WrongPassword!",
            user.getPasswordHash()
        )).thenReturn(false);

        assertThrows(
            InvalidCredentialsException.class,
            () -> authenticationService.authenticate(
                new LoginCommand(
                    user.getEmail(),
                    "WrongPassword!"
                )
            )
        );

        verifyNoInteractions(tokenProvider);
    }

    @Test
    void shouldRejectDisabledUser() {
        user.deactivate();

        when(userRepository.findByEmail(user.getEmail()))
            .thenReturn(Optional.of(user));

        when(passwordHasher.matches(
            "CorrectPassword!",
            user.getPasswordHash()
        )).thenReturn(true);

        assertThrows(
            InvalidCredentialsException.class,
            () -> authenticationService.authenticate(
                new LoginCommand(
                    user.getEmail(),
                    "CorrectPassword!"
                )
            )
        );

        verifyNoInteractions(tokenProvider);
    }

    @Test
    void shouldNormalizeEmail() {
        when(userRepository.findByEmail("analyst@example.com"))
            .thenReturn(Optional.of(user));

        when(passwordHasher.matches(
            "CorrectPassword!",
            user.getPasswordHash()
        )).thenReturn(true);

        when(tokenProvider.generateToken(user))
            .thenReturn("generated-jwt");

        AuthenticationResult result =
            authenticationService.authenticate(
                new LoginCommand(
                    "  ANALYST@EXAMPLE.COM  ",
                    "CorrectPassword!"
                )
            );

        assertEquals(user.getEmail(), result.email());

        verify(userRepository)
            .findByEmail("analyst@example.com");
    }

    @Test
    void shouldRejectBlankEmail() {
        assertThrows(
            InvalidCredentialsException.class,
            () -> authenticationService.authenticate(
                new LoginCommand("", "SomePassword!")
            )
        );

        verifyNoInteractions(userRepository, tokenProvider);
    }

    @Test
    void shouldRejectBlankPassword() {
        assertThrows(
            InvalidCredentialsException.class,
            () -> authenticationService.authenticate(
                new LoginCommand(user.getEmail(), " ")
            )
        );

        verifyNoInteractions(userRepository, tokenProvider);
    }

    @Test
    void shouldRejectNullCommand() {
        assertThrows(
            InvalidCredentialsException.class,
            () -> authenticationService.authenticate(null)
        );

        verifyNoInteractions(userRepository, tokenProvider);
    }

    @Test
    void shouldRejectPasswordExceedingBCryptByteLimit() {
        String longPassword = "é".repeat(37);

        assertThrows(
            InvalidCredentialsException.class,
            () -> authenticationService.authenticate(
                new LoginCommand(
                    user.getEmail(),
                    longPassword
                )
            )
        );

        verifyNoInteractions(userRepository, tokenProvider);
    }
}
