package com.placeprep.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Data Transfer Object for Groq API messages.
 */
@Data
@AllArgsConstructor
public class GroqMessage {
    private String role;
    private String content;
}
