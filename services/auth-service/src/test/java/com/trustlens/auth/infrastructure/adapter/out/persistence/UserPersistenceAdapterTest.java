package com.trustlens.auth.infrastructure.adapter.out.persistence;

import com.trustlens.auth.TestcontainersConfiguration;
import com.trustlens.auth.application.port.out.UserRepository;
import com.trustlens.auth.domain.model.Role;
import com.trustlens.auth.domain.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    properties = "trustlens.bootstrap.admin.enabled=false"
)
@Import(TestcontainersConfiguration.class)
class UserPersistenceAdapterTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JpaUserRepository jpaUserRepository;

    @BeforeEach
    void setUp() {
        jpaUserRepository.deleteAll();
    }

    private User createUser(String email) {
        Instant now = Instant.now();

        return new User(
            UUID.randomUUID(),
            email,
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
    void shouldSaveUser() {
        User user = createUser("analyst@example.com");

        User savedUser = userRepository.save(user);

        assertEquals(user.getId(), savedUser.getId());
        assertEquals(user.getEmail(), savedUser.getEmail());
        assertEquals(user.getRole(), savedUser.getRole());
        assertTrue(userRepository.findById(user.getId()).isPresent());
    }

    @Test
    void shouldFindUserById() {
        User user = userRepository.save(
            createUser("analyst@example.com")
        );

        User foundUser = userRepository.findById(user.getId())
            .orElseThrow();

        assertEquals(user.getId(), foundUser.getId());
        assertEquals(user.getEmail(), foundUser.getEmail());
    }

    @Test
    void shouldFindUserByEmail() {
        User user = userRepository.save(
            createUser("analyst@example.com")
        );

        User foundUser = userRepository
            .findByEmail("analyst@example.com")
            .orElseThrow();

        assertEquals(user.getId(), foundUser.getId());
    }

    @Test
    void shouldReturnEmptyForUnknownUser() {
        assertTrue(
            userRepository.findById(UUID.randomUUID()).isEmpty()
        );

        assertTrue(
            userRepository.findByEmail("unknown@example.com").isEmpty()
        );
    }

    @Test
    void shouldCheckIfEmailExists() {
        userRepository.save(
            createUser("analyst@example.com")
        );

        assertTrue(
            userRepository.existsByEmail("analyst@example.com")
        );

        assertFalse(
            userRepository.existsByEmail("unknown@example.com")
        );
    }

    @Test
    void shouldRejectDuplicateEmail() {
        userRepository.save(
            createUser("analyst@example.com")
        );

        assertThrows(
            DataIntegrityViolationException.class,
            () -> userRepository.save(
                createUser("analyst@example.com")
            )
        );
    }

    @Test
    void shouldUpdateUserRole() {
        User user = userRepository.save(
            createUser("analyst@example.com")
        );

        user.changeRole(Role.ADMIN);
        userRepository.save(user);

        User updatedUser = userRepository.findById(user.getId())
            .orElseThrow();

        assertEquals(Role.ADMIN, updatedUser.getRole());
    }

    @Test
    void shouldPersistDisabledUser() {
        User user = userRepository.save(
            createUser("analyst@example.com")
        );

        user.deactivate();
        userRepository.save(user);

        User updatedUser = userRepository.findById(user.getId())
            .orElseThrow();

        assertFalse(updatedUser.isEnabled());
    }
}
