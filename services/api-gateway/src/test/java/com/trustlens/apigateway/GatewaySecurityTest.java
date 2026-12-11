package com.trustlens.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureWebTestClient
class GatewaySecurityTest {

    @Autowired
    private WebTestClient client;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add(
            "trustlens.security.jwt.public-key-path",
            () -> TestJwtKeys.PUBLIC_KEY_PATH.toString()
        );
    }

    @Test
    void shouldExposeHealthEndpoint() {
        client.get()
            .uri("/actuator/health")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.status").isEqualTo("UP");
    }

    @Test
    void shouldRejectUnauthenticatedProfileRequest() {
        client.get()
            .uri("/api/auth/me")
            .exchange()
            .expectStatus().isUnauthorized();
    }

    @Test
    void shouldRejectUnauthenticatedUsersRequest() {
        client.get()
            .uri("/api/users")
            .exchange()
            .expectStatus().isUnauthorized();
    }

    @Test
    void shouldRejectInvalidToken() {
        client.get()
            .uri("/api/auth/me")
            .headers(headers ->
                headers.setBearerAuth("invalid-token"))
            .exchange()
            .expectStatus().isUnauthorized();
    }

    @Test
    void shouldAllowConfiguredCorsOrigin() {
        client.options()
            .uri("/api/auth/login")
            .header("Origin", "http://localhost:4200")
            .header("Access-Control-Request-Method", "POST")
            .header("Access-Control-Request-Headers", "content-type")
            .exchange()
            .expectStatus().isOk()
            .expectHeader()
            .valueEquals(
                "Access-Control-Allow-Origin",
                "http://localhost:4200"
            );
    }

    @Test
    void shouldRejectUntrustedCorsOrigin() {
        client.options()
            .uri("/api/auth/login")
            .header("Origin", "https://untrusted.example")
            .header("Access-Control-Request-Method", "POST")
            .exchange()
            .expectStatus().isForbidden();
    }
}
