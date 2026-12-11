package com.trustlens.auth.application.port.in;

import com.trustlens.auth.application.dto.CreateUserCommand;
import com.trustlens.auth.application.dto.UserResult;
import com.trustlens.auth.domain.model.Role;

import java.util.List;
import java.util.UUID;

public interface UserManagementUseCase {

    UserResult createUser(CreateUserCommand command);

    UserResult getUser(UUID id);

    List<UserResult> getAllUsers();

    UserResult changeRole(UUID id, Role role, UUID actorId);

    UserResult changeStatus(
        UUID id,
        boolean enabled,
        UUID actorId
    );
}
