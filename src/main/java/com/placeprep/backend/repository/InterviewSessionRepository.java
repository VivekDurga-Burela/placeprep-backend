package com.placeprep.backend.repository;

import com.placeprep.backend.model.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for InterviewSession entities.
 */
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {

    /**
     * Finds all interview sessions for a specific user.
     *
     * @param userId the user ID to search for
     * @return list of interview sessions for the user
     */
    List<InterviewSession> findByUserId(Long userId);
}
