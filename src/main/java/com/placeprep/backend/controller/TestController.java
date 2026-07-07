package com.placeprep.backend.controller;

import com.placeprep.backend.service.QuestionGeneratorService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for generating test questions.
 */
@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class TestController {

    private final QuestionGeneratorService questionGeneratorService;

    public TestController(QuestionGeneratorService questionGeneratorService) {
        this.questionGeneratorService = questionGeneratorService;
    }

    /**
     * Generates multiple choice questions on a given topic.
     * Requires authentication (no @PermitAll).
     *
     * @param topic      the topic to generate questions for
     * @param difficulty the difficulty level
     * @param count      the number of questions to generate
     * @return the raw JSON string containing the questions
     */
    @GetMapping("/generate")
    public String generateMCQs(
            @RequestParam String topic,
            @RequestParam String difficulty,
            @RequestParam int count
    ) {
        return questionGeneratorService.generateMCQs(topic, difficulty, count);
    }
}
