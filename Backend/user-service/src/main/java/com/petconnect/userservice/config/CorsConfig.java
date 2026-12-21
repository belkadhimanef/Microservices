package com.petconnect.userservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Allows the Angular dev server (localhost:4200) to call the User Service.
 * Add additional origins here if you deploy the frontend elsewhere.
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Permitted origins — add production URL here when you deploy
        config.setAllowedOrigins(List.of("http://localhost:4200"));

        // Standard HTTP methods used by the Angular app
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Allow the Authorization header so the JWT interceptor works,
        // plus Content-Type for JSON request bodies
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        // Expose the Authorization header to the browser if needed
        config.setExposedHeaders(List.of("Authorization"));

        // Required for requests that carry credentials (the Bearer token)
        config.setAllowCredentials(true);

        // Cache the preflight response for 1 hour to reduce OPTIONS round-trips
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
