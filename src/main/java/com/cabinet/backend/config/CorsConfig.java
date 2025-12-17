package com.cabinet.backend.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // ORIGINES AUTORISÉES
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:5173",// Frontend local
                "http://localhost:3000"
        ));

        // MÉTHODES AUTORISÉES
        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
        ));

        // HEADERS AUTORISÉS
        config.setAllowedHeaders(List.of("*"));

        // PERMETTRE TOKENS / COOKIES
        config.setAllowCredentials(true);

        // CACHE CORS (1h)
        config.setMaxAge(3600L);

        // APPLIQUER CORS SUR TOUTE L’APP
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}

