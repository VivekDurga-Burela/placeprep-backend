package com.placeprep.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration for password encoding only.
 * Spring Security is disabled in BackendApplication to allow basic testing.
 */
@Configuration
public class SecurityConfig {

    /**
     * Defines the password hashing algorithm used during registration and login validation.
     * {@code @Bean} registers this encoder in the Spring container so it can be injected elsewhere.
     *
     * @return a BCrypt password encoder instance
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
