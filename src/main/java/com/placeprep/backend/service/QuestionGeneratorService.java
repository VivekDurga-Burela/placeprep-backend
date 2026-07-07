package com.placeprep.backend.service;

import com.placeprep.backend.dto.GroqMessage;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * Service for generating multiple choice questions using Groq AI.
 */
@Service
public class QuestionGeneratorService {

    private final GroqService groqService;

    public QuestionGeneratorService(GroqService groqService) {
        this.groqService = groqService;
    }

    /**
     * Generates multiple choice questions on a given topic.
     *
     * @param topic      the topic to generate questions for
     * @param difficulty the difficulty level
     * @param count      the number of questions to generate
     * @return the raw JSON string containing the questions
     */
    public String generateMCQs(String topic, String difficulty, int count) {
        String systemPrompt = String.format(
                "You are an expert technical interviewer. Generate exactly %d multiple choice questions on '%s' at '%s' difficulty. Return ONLY a valid JSON array, no markdown, no extra text, in this exact format: [{\"question\":\"...\",\"options\":[\"A. ...\",\"B. ...\",\"C. ...\",\"D. ...\"],\"correctAnswer\":\"A\"}]",
                count, topic, difficulty
        );

        GroqMessage systemMessage = new GroqMessage("system", systemPrompt);
        List<GroqMessage> messages = Arrays.asList(systemMessage);

        String response = groqService.getChatCompletion(messages);

        // Strip markdown code fences if present
        if (response.contains("```json")) {
            response = response.replace("```json", "").replace("```", "").trim();
        } else if (response.contains("```")) {
            response = response.replace("```", "").trim();
        }

        return response;
    }
}
