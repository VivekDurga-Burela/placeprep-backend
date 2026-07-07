package com.placeprep.backend.controller;

import com.placeprep.backend.config.JwtUtil;
import com.placeprep.backend.model.User;
import com.placeprep.backend.repository.UserRepository;
import com.placeprep.backend.service.InterviewService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for mock interview functionality.
 */
@RestController
@RequestMapping("/api/interview")
@CrossOrigin(origins = "*")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Starts a new interview session.
     *
     * @param requestBody map containing "topic"
     * @param httpRequest the HTTP request
     * @return map containing sessionId and firstQuestion
     */
    @PostMapping("/start")
    public ResponseEntity<?> startInterview(@RequestBody Map<String, String> requestBody, HttpServletRequest httpRequest) {
        String topic = requestBody.get("topic");
        if (topic == null || topic.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Topic is required");
        }

        Long userId = getCurrentUserId(httpRequest);
        Map<String, Object> response = interviewService.startInterview(userId, topic);
        return ResponseEntity.ok(response);
    }

    /**
     * Responds to an interview with a user answer.
     *
     * @param requestBody map containing "sessionId" and "answer"
     * @param httpRequest the HTTP request
     * @return map containing aiResponse
     */
    @PostMapping("/respond")
    public ResponseEntity<?> respondToInterview(@RequestBody Map<String, Object> requestBody, HttpServletRequest httpRequest) {
        Long sessionId = Long.valueOf(requestBody.get("sessionId").toString());
        String answer = (String) requestBody.get("answer");

        if (sessionId == null || answer == null || answer.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("sessionId and answer are required");
        }

        getCurrentUserId(httpRequest); // Validate authentication
        Map<String, Object> response = interviewService.respondToInterview(sessionId, answer);
        return ResponseEntity.ok(response);
    }

    /**
     * Ends an interview session and generates feedback.
     *
     * @param requestBody map containing "sessionId"
     * @param httpRequest the HTTP request
     * @return map containing feedbackReport
     */
    @PostMapping("/end")
    public ResponseEntity<?> endInterview(@RequestBody Map<String, Long> requestBody, HttpServletRequest httpRequest) {
        Long sessionId = requestBody.get("sessionId");
        if (sessionId == null) {
            return ResponseEntity.badRequest().body("sessionId is required");
        }

        getCurrentUserId(httpRequest); // Validate authentication
        Map<String, Object> response = interviewService.endInterview(sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets a session with full message history.
     *
     * @param sessionId the session ID
     * @param httpRequest the HTTP request
     * @return map containing session details and messages
     */
    @GetMapping("/{sessionId}")
    public ResponseEntity<?> getSession(@PathVariable Long sessionId, HttpServletRequest httpRequest) {
        getCurrentUserId(httpRequest); // Validate authentication
        Map<String, Object> response = interviewService.getSession(sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets the current user ID from the Authorization header.
     *
     * @param request the HTTP request
     * @return the user ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Authorization header missing or invalid");
        }

        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
