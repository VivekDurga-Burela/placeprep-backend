package com.placeprep.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object returned after a successful login.
 * {@code @Data} generates getters/setters for JSON serialization.
 * {@code @NoArgsConstructor} and {@code @AllArgsConstructor} provide constructors for Jackson and manual construction.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String name;
    private String email;
    private String role;
}
