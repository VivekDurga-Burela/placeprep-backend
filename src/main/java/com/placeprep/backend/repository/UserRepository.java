package com.placeprep.backend.repository;

import com.placeprep.backend.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link User} entities.
 * {@code JpaRepository<User, Long>} provides CRUD operations and sets the entity type and primary key type.
 * Spring automatically creates a bean implementation at runtime — no manual SQL required.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Spring Data derives the query from the method name: SELECT * FROM users WHERE email = ?
     *
     * @param email the email address to search for
     * @return an {@code Optional} containing the user if found, or empty if not
     */
    Optional<User> findByEmail(String email);
}
