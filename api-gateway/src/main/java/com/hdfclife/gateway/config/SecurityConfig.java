package com.hdfclife.gateway.config;

import com.hdfclife.gateway.exceptions.AuthExceptionHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authorization.AuthorizationContext;
import reactor.core.publisher.Mono;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final AuthExceptionHandler authExceptionHandler;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .logout(ServerHttpSecurity.LogoutSpec::disable)

                .authorizeExchange(auth -> auth
                        .pathMatchers(
                                "/api/auth/**",
                                "/api/signup/**",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/actuator/**",
                                "/api/crypto/publicKey"
                        ).permitAll()

                        .pathMatchers("/events/**")
                        .access((a, c) -> hasRole(c, "user"))

                        .pathMatchers("/drift-check/**")
                        .access((a, c) -> hasRole(c, "auditor"))

                        .pathMatchers("/correct/**")
                        .access((a, c) -> hasRole(c, "admin"))

                        .anyExchange().authenticated()
                )

                .exceptionHandling(e -> e
                        .authenticationEntryPoint(authExceptionHandler)
                        .accessDeniedHandler(authExceptionHandler)
                )

                .addFilterAt(jwtAuthFilter, SecurityWebFiltersOrder.AUTHENTICATION)

                .build();
    }

    private Mono<AuthorizationDecision> hasRole(
            AuthorizationContext ctx,
            String role
    ) {
        List<String> roles = ctx.getExchange().getAttribute("roles");

        return Mono.just(
                new AuthorizationDecision(
                        roles != null && roles.contains(role)
                )
        );
    }
}
