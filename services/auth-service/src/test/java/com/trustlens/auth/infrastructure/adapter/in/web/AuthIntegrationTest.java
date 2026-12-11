package com.trustlens.auth.infrastructure.adapter.in.web;

import com.trustlens.auth.TestJwtConfiguration;
import com.trustlens.auth.TestcontainersConfiguration;
import com.trustlens.auth.application.dto.CreateUserCommand;
import com.trustlens.auth.application.port.in.UserManagementUseCase;
import com.trustlens.auth.domain.model.Role;
import com.trustlens.auth.infrastructure.adapter.out.persistence.JpaUserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "trustlens.bootstrap.admin.enabled=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({
    TestcontainersConfiguration.class,
    TestJwtConfiguration.class
})
class AuthIntegrationTest {

    private static final String PASSWORD = "IntegrationTest123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserManagementUseCase userManagementUseCase;

    @Autowired
    private JpaUserRepository jpaUserRepository;

    private UUID adminId;
    private UUID analystId;

    @BeforeEach
    void setUp() {
        jpaUserRepository.deleteAll();

        adminId = userManagementUseCase.createUser(
            new CreateUserCommand(
                "admin@example.com",
                PASSWORD,
                "Test",
                "Admin",
                Role.ADMIN
            )
        ).id();

        analystId = userManagementUseCase.createUser(
            new CreateUserCommand(
                "analyst@example.com",
                PASSWORD,
                "Test",
                "Analyst",
                Role.ANALYST
            )
        ).id();

        userManagementUseCase.createUser(
            new CreateUserCommand(
                "viewer@example.com",
                PASSWORD,
                "Test",
                "Viewer",
                Role.VIEWER
            )
        );
    }

    @Test
    void shouldLoginWithValidCredentials() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody("admin@example.com", PASSWORD)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.role").value("ADMIN"))
            .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void shouldRejectInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody("admin@example.com", "wrong")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody("invalid-email", "")))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/users"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidToken() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                .header("Authorization", "Bearer invalid-token"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnCurrentUser() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                .header("Authorization", bearer("analyst@example.com")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("analyst@example.com"))
            .andExpect(jsonPath("$.role").value("ANALYST"));
    }

    @Test
    void shouldAllowAdminToListUsers() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", bearer("admin@example.com")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void shouldRejectAnalystAccessToUserManagement() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", bearer("analyst@example.com")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectViewerAccessToUserManagement() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", bearer("viewer@example.com")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToCreateUser() throws Exception {
        mockMvc.perform(post("/api/users")
                .header("Authorization", bearer("admin@example.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "email": "new@example.com",
                                  "password": "NewPassword123!",
                                  "firstName": "New",
                                  "lastName": "User",
                                  "role": "VIEWER"
                                }
                                """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.role").value("VIEWER"))
            .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {
        mockMvc.perform(post("/api/users")
                .header("Authorization", bearer("admin@example.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "email": "analyst@example.com",
                                  "password": "NewPassword123!",
                                  "firstName": "Duplicate",
                                  "lastName": "User",
                                  "role": "VIEWER"
                                }
                                """))
            .andExpect(status().isConflict());
    }

    @Test
    void shouldAllowAdminToChangeUserRole() throws Exception {
        mockMvc.perform(patch("/api/users/{id}/role", analystId)
                .header("Authorization", bearer("admin@example.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {"role": "VIEWER"}
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.role").value("VIEWER"));
    }

    @Test
    void shouldRejectAdminChangingOwnRole() throws Exception {
        mockMvc.perform(patch("/api/users/{id}/role", adminId)
                .header("Authorization", bearer("admin@example.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {"role": "VIEWER"}
                                """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectAdminDeactivatingOwnAccount() throws Exception {
        mockMvc.perform(patch("/api/users/{id}/status", adminId)
                .header("Authorization", bearer("admin@example.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {"enabled": false}
                                """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldPreventDisabledUserFromLoggingIn() throws Exception {
        mockMvc.perform(patch("/api/users/{id}/status", analystId)
                .header("Authorization", bearer("admin@example.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {"enabled": false}
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.enabled").value(false));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody("analyst@example.com", PASSWORD)))
            .andExpect(status().isUnauthorized());
    }

    private String bearer(String email) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody(email, PASSWORD)))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        return "Bearer " + objectMapper.readTree(response)
            .get("accessToken").asText();
    }

    private String loginBody(String email, String password) {
        return objectMapper.createObjectNode()
            .put("email", email)
            .put("password", password)
            .toString();
    }
}
