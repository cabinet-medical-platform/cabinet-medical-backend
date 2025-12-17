package com.cabinet.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // ✅ routes autorisées temporairement (DEV)
                        .requestMatchers(
                                "/api/patients/**",
                                "/api/admin/dashboard/**",
                                "/api/admin/cabinets/**"
                        ).permitAll()

                        // 🔒 tout le reste est protégé
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
