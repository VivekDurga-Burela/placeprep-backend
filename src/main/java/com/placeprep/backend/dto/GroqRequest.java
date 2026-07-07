package com.placeprep.backend.dto;

import lombok.Data;
import java.util.List;

/**
 * Data Transfer Object for Groq API requests.
 */
@Data
public class GroqRequest {
    private String model;
    private List<GroqMessage> messages;
    private Double temperature = 0.7;
}
