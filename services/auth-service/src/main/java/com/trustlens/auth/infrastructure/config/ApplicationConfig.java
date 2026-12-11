package com.trustlens.auth.infrastructure.config;

import com.trustlens.auth.application.port.in.AuthenticationUseCase;
import com.trustlens.auth.application.port.out.PasswordHasher;
import com.trustlens.auth.application.port.out.TokenProvider;
import com.trustlens.auth.application.port.out.UserRepository;
import com.trustlens.auth.application.service.AuthenticationService;
import com.trustlens.auth.application.port.in.UserManagementUseCase;
import com.trustlens.auth.application.service.UserManagementService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public AuthenticationUseCase authenticationUseCase(
        UserRepository userRepository,
        PasswordHasher passwordHasher,
        TokenProvider tokenProvider
    ) {
        return new AuthenticationService(
            userRepository,
            passwordHasher,
            tokenProvider
        );
    }

    @Bean
    public UserManagementUseCase userManagementUseCase(
        UserRepository userRepository,
        PasswordHasher passwordHasher
    ) {
        return new UserManagementService(
            userRepository,
            passwordHasher
        );
    }
}
