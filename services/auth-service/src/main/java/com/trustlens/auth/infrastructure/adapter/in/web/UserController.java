package com.trustlens.auth.infrastructure.adapter.in.web;

import com.trustlens.auth.application.dto.CreateUserCommand;
import com.trustlens.auth.application.dto.UserResult;
import com.trustlens.auth.application.port.in.UserManagementUseCase;
import com.trustlens.auth.infrastructure.adapter.in.web.dto.*;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserManagementUseCase userManagementUseCase;

    public UserController(
        UserManagementUseCase userManagementUseCase
    ) {
        this.userManagementUseCase = userManagementUseCase;
    }

    @PostMapping
    public ResponseEntity<UserResult> createUser(
        @Valid @RequestBody CreateUserRequest request
    ) {
        UserResult result = userManagementUseCase.createUser(
            new CreateUserCommand(
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName(),
                request.role()
            )
        );

        return ResponseEntity
            .created(URI.create("/api/users/" + result.id()))
            .body(result);
    }

    @GetMapping
    public List<UserResult> getAllUsers() {
        return userManagementUseCase.getAllUsers();
    }

    @GetMapping("/{id}")
    public UserResult getUser(@PathVariable UUID id) {
        return userManagementUseCase.getUser(id);
    }

    @PatchMapping("/{id}/role")
    public UserResult changeRole(
        @PathVariable UUID id,
        @Valid @RequestBody ChangeRoleRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return userManagementUseCase.changeRole(
            id,
            request.role(),
            UUID.fromString(jwt.getSubject())
        );
    }

    @PatchMapping("/{id}/status")
    public UserResult changeStatus(
        @PathVariable UUID id,
        @Valid @RequestBody ChangeStatusRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return userManagementUseCase.changeStatus(
            id,
            request.enabled(),
            UUID.fromString(jwt.getSubject())
        );
    }
}
