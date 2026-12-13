package com.trustlens.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsWebFilter corsWebFilter(
        @Value("${FRONTEND_ORIGIN:http://localhost:4200}")
        String frontendOrigin
    ) {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of(frontendOrigin));

        config.setAllowedMethods(List.of(
            "GET",
            "POST",
            "PUT",
            "PATCH",
            "DELETE",
            "OPTIONS"
        ));

        config.setAllowedHeaders(List.of(
            "Authorization",
            "Content-Type"
        ));

        config.setExposedHeaders(List.of("Location"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        CorsConfiguration websocketConfig =
            new CorsConfiguration();

        websocketConfig.setAllowedOrigins(List.of(
            frontendOrigin,
            "http://localhost:8080"
        ));

        websocketConfig.setAllowedMethods(List.of("GET"));
        websocketConfig.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/api/**", config);

        source.registerCorsConfiguration(
            "/ws/notifications",
            websocketConfig
        );

        return new CorsWebFilter(source);
    }
}
