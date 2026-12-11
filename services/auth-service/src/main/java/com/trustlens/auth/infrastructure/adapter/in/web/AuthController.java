package com.trustlens.auth.infrastructure.adapter.in.web;

import com.trustlens.auth.application.dto.AuthenticationResult;
import com.trustlens.auth.application.dto.LoginCommand;
import com.trustlens.auth.application.port.in.AuthenticationUseCase;
import com.trustlens.auth.infrastructure.adapter.in.web.dto.LoginRequest;
import com.trustlens.auth.infrastructure.adapter.in.web.dto.LoginResponse;

import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.trustlens.auth.application.dto.UserResult;
import com.trustlens.auth.application.port.in.UserManagementUseCase;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationUseCase authenticationUseCase;
    private final UserManagementUseCase userManagementUseCase;

    public AuthController(
        AuthenticationUseCase authenticationUseCase,
        UserManagementUseCase userManagementUseCase
    ) {
        this.authenticationUseCase = authenticationUseCase;
        this.userManagementUseCase = userManagementUseCase;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResult> getCurrentUser(
        @AuthenticationPrincipal Jwt jwt
    ) {
        UserResult result = userManagementUseCase.getUser(
            UUID.fromString(jwt.getSubject())
        );

        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(result);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
        @Valid @RequestBody LoginRequest request
    ) {
        LoginCommand command = new LoginCommand(
            request.email(),
            request.password()
        );

        AuthenticationResult result =
            authenticationUseCase.authenticate(command);

        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(LoginResponse.from(result));
    }
}
