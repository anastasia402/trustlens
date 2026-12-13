package com.trustlens.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityFilterChain(
        ServerHttpSecurity http,
        ReactiveJwtAuthenticationConverterAdapter converter
    ) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
            .formLogin(ServerHttpSecurity.FormLoginSpec::disable)

            .securityContextRepository(
                NoOpServerSecurityContextRepository.getInstance()
            )

            .authorizeExchange(exchange -> exchange

                .pathMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()

                .pathMatchers(
                    HttpMethod.POST,
                    "/api/auth/login"
                ).permitAll()

                .pathMatchers(
                    HttpMethod.GET,
                    "/actuator/health"
                ).permitAll()

                .pathMatchers(
                    HttpMethod.GET,
                    "/api/auth/me"
                ).hasAnyRole("ADMIN", "ANALYST", "VIEWER")

                .pathMatchers(
                    "/api/users",
                    "/api/users/**",
                    "/actuator/info"
                ).hasRole("ADMIN")

                .pathMatchers(
                    HttpMethod.GET,
                    "/api/sellers",
                    "/api/sellers/**",
                    "/api/listings",
                    "/api/listings/**",
                    "/api/reviews",
                    "/api/reviews/**"
                ).hasAnyRole("ADMIN", "ANALYST", "VIEWER")

                .pathMatchers(
                    HttpMethod.POST,
                    "/api/sellers",
                    "/api/listings",
                    "/api/reviews"
                ).hasRole("ADMIN")

                .pathMatchers(
                    HttpMethod.GET,
                    "/api/risk/**"
                ).hasAnyRole("ADMIN", "ANALYST", "VIEWER")

                .pathMatchers(
                    HttpMethod.GET,
                    "/api/investigations/assigned-to-me",
                    "/api/investigations/*/notes"
                ).hasAnyRole("ADMIN", "ANALYST")

                .pathMatchers(
                    HttpMethod.GET,
                    "/api/investigations",
                    "/api/investigations/**"
                ).hasAnyRole("ADMIN", "ANALYST", "VIEWER")

                .pathMatchers(
                    HttpMethod.POST,
                    "/api/investigations/*/claim",
                    "/api/investigations/*/resolve",
                    "/api/investigations/*/notes"
                ).hasAnyRole("ADMIN", "ANALYST")

                .pathMatchers("/ws/notifications")
                .permitAll()

                .pathMatchers(
                    HttpMethod.GET,
                    "/api/notifications",
                    "/api/notifications/**"
                )
                .hasAnyRole("ADMIN", "ANALYST", "VIEWER")

                .anyExchange().denyAll()
            )

            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(converter)
                )
            )

            .build();
    }

    @Bean
    public ReactiveJwtAuthenticationConverterAdapter
    jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
            new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
            new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
            authoritiesConverter
        );

        return new ReactiveJwtAuthenticationConverterAdapter(
            converter
        );
    }
}
