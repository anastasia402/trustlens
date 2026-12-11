package com.trustlens.auth.application.service;

import com.trustlens.auth.application.dto.CreateUserCommand;
import com.trustlens.auth.application.dto.UserResult;
import com.trustlens.auth.application.port.in.UserManagementUseCase;
import com.trustlens.auth.application.port.out.PasswordHasher;
import com.trustlens.auth.application.port.out.UserRepository;
import com.trustlens.auth.domain.exception.DuplicateEmailException;
import com.trustlens.auth.domain.exception.UserNotFoundException;
import com.trustlens.auth.domain.exception.UserOperationException;
import com.trustlens.auth.domain.model.Role;
import com.trustlens.auth.domain.model.User;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class UserManagementService
    implements UserManagementUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public UserManagementService(
        UserRepository userRepository,
        PasswordHasher passwordHasher
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public UserResult createUser(CreateUserCommand command) {
        validateCommand(command);

        String email = command.email().strip()
            .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException();
        }

        Instant now = Instant.now();

        User user = new User(
            UUID.randomUUID(),
            email,
            passwordHasher.hash(command.password()),
            command.firstName().strip(),
            command.lastName().strip(),
            command.role(),
            true,
            now,
            now
        );

        return UserResult.from(userRepository.save(user));
    }

    @Override
    public UserResult getUser(UUID id) {
        return UserResult.from(findUser(id));
    }

    @Override
    public List<UserResult> getAllUsers() {
        return userRepository.findAll()
            .stream()
            .map(UserResult::from)
            .toList();
    }

    @Override
    public UserResult changeRole(
        UUID id,
        Role role,
        UUID actorId
    ) {
        if (role == null) {
            throw new UserOperationException("Role is required");
        }

        if (id.equals(actorId)) {
            throw new UserOperationException(
                "You cannot change your own role"
            );
        }

        User user = findUser(id);
        user.changeRole(role);

        return UserResult.from(userRepository.save(user));
    }

    @Override
    public UserResult changeStatus(
        UUID id,
        boolean enabled,
        UUID actorId
    ) {
        if (id.equals(actorId) && !enabled) {
            throw new UserOperationException(
                "You cannot deactivate your own account"
            );
        }

        User user = findUser(id);

        if (enabled) {
            user.activate();
        } else {
            user.deactivate();
        }

        return UserResult.from(userRepository.save(user));
    }

    private User findUser(UUID id) {
        return userRepository.findById(id)
            .orElseThrow(UserNotFoundException::new);
    }

    private void validateCommand(CreateUserCommand command) {
        if (command == null
            || command.email() == null
            || command.email().isBlank()
            || command.email().strip().length() > 255
            || command.firstName() == null
            || command.firstName().isBlank()
            || command.firstName().strip().length() > 100
            || command.lastName() == null
            || command.lastName().isBlank()
            || command.lastName().strip().length() > 100
            || command.role() == null
            || command.password() == null
            || command.password().isBlank()
            || command.password().length() < 12
            || command.password()
            .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new UserOperationException("Invalid user data");
        }
    }
}
