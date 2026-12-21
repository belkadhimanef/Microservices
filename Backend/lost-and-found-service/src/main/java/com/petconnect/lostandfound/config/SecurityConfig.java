package com.petconnect.lostandfound.config;

import com.petconnect.lostandfound.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Stateless security configuration.
 *
 * <p>Public read access is intentional for report listings and details – users
 * should be able to browse reports without logging in.  All write operations
 * (create, update, close, photo upload/delete) require a valid JWT.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sm ->
                    sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Swagger UI – always public
                .requestMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/api-docs/**",
                        "/v3/api-docs/**"
                ).permitAll()
                // Public read access to reports and their photos
                .requestMatchers(HttpMethod.GET, "/api/signalements/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/photos/**").permitAll()
                // Static files served for uploaded images
                .requestMatchers("/uploads/**").permitAll()
                // Everything else (POST, PUT, PATCH, DELETE) requires authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Declares a UserDetailsService bean so Spring Boot does not auto-generate
     * a random password on startup. This service never calls it — authentication
     * is handled entirely by the JWT filter.
     */
    @Bean
    public UserDetailsService noOpUserDetailsService() {
        return username -> {
            throw new UsernameNotFoundException("No local user store in this service");
        };
    }
}
