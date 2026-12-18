package com.trustlens.investigation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.lambda.LambdaClient;

import java.time.Duration;

@Configuration
public class LambdaConfig {

    @Bean(destroyMethod = "close")
    public LambdaClient lambdaClient(
        @Value("${trustlens.aws.region}") String region
    ) {
        return LambdaClient.builder()
            .region(Region.of(region))
            .overrideConfiguration(
                ClientOverrideConfiguration.builder()
                    .apiCallTimeout(Duration.ofSeconds(40))
                    .apiCallAttemptTimeout(Duration.ofSeconds(35))
                    .build()
            )
            .build();
    }
}
