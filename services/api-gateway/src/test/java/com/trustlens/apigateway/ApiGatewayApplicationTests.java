package com.trustlens.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class ApiGatewayApplicationTests {

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add(
            "trustlens.security.jwt.public-key-path",
            () -> TestJwtKeys.PUBLIC_KEY_PATH.toString()
        );
    }

    @Test
    void contextLoads() {
    }
}
