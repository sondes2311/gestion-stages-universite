package com.universite.stages.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationManager authenticationManager)
            throws Exception {

        http

            // Partager le même AuthenticationManager
            .authenticationManager(authenticationManager)

            // Authentification SSR avec session
            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.IF_REQUIRED
                )
            )

            // Autorisations SSR
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/login",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/error"
                ).permitAll()

                .requestMatchers(
                    "/etudiants/**",
                    "/enseignants/**",
                    "/entreprises/**",
                    "/affectations/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/stages/nouveau",
                    "/stages/enregistrer"
                ).hasRole("ADMIN")

                .requestMatchers("/espace-enseignant/**")
                    .hasRole("ENSEIGNANT")

                .requestMatchers("/espace-etudiant/**")
                    .hasRole("ETUDIANT")

                .requestMatchers("/stages/**")
                    .authenticated()

                .anyRequest().authenticated()
            )

            // Connexion SSR
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .failureUrl("/login?error")

                .successHandler((request, response, authentication) -> {

                    var roles = authentication.getAuthorities();

                    if (roles.stream().anyMatch(a ->
                            a.getAuthority().equals("ROLE_ADMIN"))) {

                        response.sendRedirect("/etudiants");

                    } else if (roles.stream().anyMatch(a ->
                            a.getAuthority().equals("ROLE_ENSEIGNANT"))) {

                        response.sendRedirect("/espace-enseignant");

                    } else if (roles.stream().anyMatch(a ->
                            a.getAuthority().equals("ROLE_ETUDIANT"))) {

                        response.sendRedirect("/espace-etudiant");

                    } else {

                        response.sendRedirect("/login?error");
                    }
                })
                .permitAll()
            )

            // Déconnexion SSR
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}