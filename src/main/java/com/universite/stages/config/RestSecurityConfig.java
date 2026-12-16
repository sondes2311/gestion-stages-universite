package com.universite.stages.config;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

@Configuration
@EnableMethodSecurity
public class RestSecurityConfig {

    // ==========================================
    // 1. REST Security - JWT / Stateless
    // ==========================================

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http

            .securityMatcher("/api/**")

            .csrf(AbstractHttpConfigurer::disable)

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .logout(AbstractHttpConfigurer::disable)

            .requestCache(AbstractHttpConfigurer::disable)

            .authorizeHttpRequests(auth -> auth

                // ==============================
                // AUTHENTICATION
                // ==============================

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/me"
                ).hasAnyRole(
                    "ADMIN",
                    "ENSEIGNANT",
                    "ETUDIANT"
                )


                // ==============================
                // ADMINISTRATOR
                // ==============================

                .requestMatchers(
                    "/api/dashboard/**",
                    "/api/etudiants",
                    "/api/etudiants/**",
                    "/api/enseignants",
                    "/api/enseignants/**",
                    "/api/entreprises",
                    "/api/entreprises/**"
                ).hasRole("ADMIN")


                // ==============================
                // INTERNSHIPS
                // ==============================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/stages",
                    "/api/stages/{id}"
                ).hasAnyRole(
                    "ADMIN",
                    "ENSEIGNANT",
                    "ETUDIANT"
                )

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/stages"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/stages/{id}"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/stages/{id}/avancement"
                ).hasRole("ETUDIANT")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/stages/{id}/validation"
                ).hasRole("ENSEIGNANT")


                // ==============================
                // OBSERVATIONS
                // ==============================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/stages/{stageId}/observations"
                ).hasAnyRole(
                    "ADMIN",
                    "ENSEIGNANT",
                    "ETUDIANT"
                )

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/stages/{stageId}/observations"
                ).hasRole("ENSEIGNANT")


                // ==============================
                // MEETINGS
                // ==============================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/stages/{stageId}/reunions"
                ).hasAnyRole(
                    "ADMIN",
                    "ENSEIGNANT",
                    "ETUDIANT"
                )

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/stages/{stageId}/reunions"
                ).hasRole("ENSEIGNANT")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/reunions/{id}"
                ).hasRole("ENSEIGNANT")


                // ==============================
                // DELIVERABLES
                // ==============================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/stages/{stageId}/livrables",
                    "/api/livrables/{id}"
                ).hasAnyRole(
                    "ADMIN",
                    "ENSEIGNANT",
                    "ETUDIANT"
                )

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/stages/{stageId}/livrables"
                ).hasRole("ETUDIANT")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/livrables/{id}"
                ).hasRole("ETUDIANT")
.requestMatchers("/api/notifications", "/api/notifications/**")
.hasAnyRole("ADMIN", "ENSEIGNANT", "ETUDIANT")

                // Deny all other requests
                .anyRequest().denyAll()
            )


            // ==============================
            // JWT VALIDATION
            // ==============================

            .oauth2ResourceServer(oauth2 -> oauth2

                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(
                        jwtAuthenticationConverter()
                    )
                )

                .authenticationEntryPoint(
                    (request, response, exception) -> {

                        response.setHeader(
                            "WWW-Authenticate",
                            "Bearer"
                        );

                        writeJson(
                            response,
                            401,
                            "JWT token is missing, invalid or expired."
                        );
                    }
                )

                .accessDeniedHandler(
                    (request, response, exception) ->
                        writeJson(
                            response,
                            403,
                            "Access denied."
                        )
                )
            )

            .exceptionHandling(ex -> ex

                .authenticationEntryPoint(
                    (request, response, exception) -> {

                        response.setHeader(
                            "WWW-Authenticate",
                            "Bearer"
                        );

                        writeJson(
                            response,
                            401,
                            "Authentication required."
                        );
                    }
                )

                .accessDeniedHandler(
                    (request, response, exception) ->
                        writeJson(
                            response,
                            403,
                            "Access denied."
                        )
                )
            );

        return http.build();
    }


    // ==========================================
    // 2. JWT role conversion
    // ==========================================

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");

        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        converter.setPrincipalClaimName("sub");

        return converter;
    }

    // ==========================================
    // 3. JSON error responses
    // ==========================================

    private void writeJson(
            HttpServletResponse response,
            int status,
            String message) throws IOException {

        response.setStatus(status);

        response.setContentType("application/json");

        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
            "{\"status\":" + status
            + ",\"message\":\"" + message + "\"}"
        );
    }
}
