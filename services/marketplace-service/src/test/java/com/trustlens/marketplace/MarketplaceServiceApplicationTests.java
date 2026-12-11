package com.trustlens.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(properties = {
    "trustlens.outbox.scheduling-enabled=false"
})
@Import(TestcontainersConfiguration.class)
class MarketplaceServiceApplicationTests {

    @DynamicPropertySource
    static void configureProperties(
        DynamicPropertyRegistry registry
    ) {
        registry.add(
            "trustlens.security.jwt.public-key-path",
            () -> TestJwtKeys.PUBLIC_KEY_PATH.toString()
        );
    }

    @Test
    void contextLoads() {
    }
}
