package com.placeprep.backend.service;

import com.placeprep.backend.dto.GroqMessage;
import com.placeprep.backend.model.InterviewMessage;
import com.placeprep.backend.model.InterviewSession;
import com.placeprep.backend.repository.InterviewMessageRepository;
import com.placeprep.backend.repository.InterviewSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for managing mock interview sessions.
 */
@Service
public class InterviewService {

    @Autowired
    private InterviewSessionRepository sessionRepository;

    @Autowired
    private InterviewMessageRepository messageRepository;

    @Autowired
    private GroqService groqService;

    /**
     * Starts a new interview session.
     *
     * @param userId the user ID
     * @param topic  the interview topic
     * @return map containing sessionId and firstQuestion
     */
    @Transactional
    public Map<String, Object> startInterview(Long userId, String topic) {
        InterviewSession session = new InterviewSession();
        session.setUserId(userId);
        session.setTopic(topic);
        session.setStatus(InterviewSession.InterviewStatus.IN_PROGRESS);
        session = sessionRepository.save(session);

        String systemPrompt = String.format(
                "You are a professional technical interviewer conducting a mock interview on %s for a fresher-level candidate. Ask exactly one question at a time. React naturally to previous answers. Keep questions relevant to fresher Java/CS interviews. Be encouraging.",
                topic
        );

        InterviewMessage systemMessage = new InterviewMessage();
        systemMessage.setSession(session);
        systemMessage.setRole("system");
        systemMessage.setContent(systemPrompt);
        messageRepository.save(systemMessage);

        List<GroqMessage> groqMessages = List.of(new GroqMessage("system", systemPrompt));
        String firstQuestion = groqService.getChatCompletion(groqMessages);

        InterviewMessage assistantMessage = new InterviewMessage();
        assistantMessage.setSession(session);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(firstQuestion);
        messageRepository.save(assistantMessage);

        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", session.getId());
        response.put("firstQuestion", firstQuestion);
        return response;
    }

    /**
     * Responds to an interview with a user answer.
     *
     * @param sessionId the session ID
     * @param userAnswer the user's answer
     * @return map containing aiResponse
     */
    @Transactional
    public Map<String, Object> respondToInterview(Long sessionId, String userAnswer) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        InterviewMessage userMessage = new InterviewMessage();
        userMessage.setSession(session);
        userMessage.setRole("user");
        userMessage.setContent(userAnswer);
        messageRepository.save(userMessage);

        List<InterviewMessage> messages = messageRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        List<GroqMessage> groqMessages = messages.stream()
                .map(msg -> new GroqMessage(msg.getRole(), msg.getContent()))
                .collect(Collectors.toList());

        String aiResponse = groqService.getChatCompletion(groqMessages);

        InterviewMessage assistantMessage = new InterviewMessage();
        assistantMessage.setSession(session);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(aiResponse);
        messageRepository.save(assistantMessage);

        Map<String, Object> response = new HashMap<>();
        response.put("aiResponse", aiResponse);
        return response;
    }

    /**
     * Ends an interview session and generates feedback.
     *
     * @param sessionId the session ID
     * @return map containing feedbackReport
     */
    @Transactional
    public Map<String, Object> endInterview(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        List<InterviewMessage> messages = messageRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        List<GroqMessage> groqMessages = messages.stream()
                .map(msg -> new GroqMessage(msg.getRole(), msg.getContent()))
                .collect(Collectors.toList());

        GroqMessage feedbackRequest = new GroqMessage("user", "Please provide feedback on this interview");
        groqMessages.add(feedbackRequest);

        String feedbackInstruction = "Based on this interview conversation, provide a structured feedback report with: 1) Overall score out of 10, 2) Three strengths demonstrated, 3) Three areas to improve, 4) One specific tip for their next interview. Be constructive and specific.";
        groqMessages.add(new GroqMessage("system", feedbackInstruction));

        String feedbackReport = groqService.getChatCompletion(groqMessages);

        session.setFeedbackReport(feedbackReport);
        session.setStatus(InterviewSession.InterviewStatus.COMPLETED);
        sessionRepository.save(session);

        Map<String, Object> response = new HashMap<>();
        response.put("feedbackReport", feedbackReport);
        return response;
    }

    /**
     * Gets a session with full message history.
     *
     * @param sessionId the session ID
     * @return map containing session details and messages
     */
    public Map<String, Object> getSession(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        List<InterviewMessage> messages = messageRepository.findBySessionIdOrderByTimestampAsc(sessionId);

        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", session.getId());
        response.put("userId", session.getUserId());
        response.put("topic", session.getTopic());
        response.put("status", session.getStatus().name());
        response.put("createdAt", session.getCreatedAt());
        response.put("feedbackReport", session.getFeedbackReport());
        response.put("messages", messages);
        return response;
    }
}
