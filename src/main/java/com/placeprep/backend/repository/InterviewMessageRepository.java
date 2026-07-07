package com.placeprep.backend.repository;

import com.placeprep.backend.model.InterviewMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for InterviewMessage entities.
 */
public interface InterviewMessageRepository extends JpaRepository<InterviewMessage, Long> {

    /**
     * Finds all messages for a specific session ordered by timestamp ascending.
     *
     * @param sessionId the session ID to search for
     * @return list of messages ordered by timestamp
     */
    List<InterviewMessage> findBySessionIdOrderByTimestampAsc(Long sessionId);
}
