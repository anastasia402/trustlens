package com.trustlens.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import com.trustlens.auth.TestJwtConfiguration;

@SpringBootTest(
    properties = "trustlens.bootstrap.admin.enabled=false"
)
@ActiveProfiles("test")
@Import({
    TestcontainersConfiguration.class,
    TestJwtConfiguration.class
})
class AuthServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
