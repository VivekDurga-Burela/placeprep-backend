package com.placeprep.backend.dto;

import lombok.Data;

/**
 * Data Transfer Object for login requests.
 * {@code @Data} generates getters/setters so Spring can bind incoming JSON to this object automatically.
 */
@Data
public class AuthRequest {

    private String email;
    private String password;
}
