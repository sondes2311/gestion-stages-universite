
package com.universite.stages.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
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

                .requestMatchers("/espace-enseignant/**")
                    .hasRole("ENSEIGNANT")

                .requestMatchers("/espace-etudiant/**")
                    .hasRole("ETUDIANT")

                .requestMatchers("/stages/**")
                    .authenticated()

                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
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
