package com.placeprep.backend.service;

import com.placeprep.backend.model.Role;
import com.placeprep.backend.model.User;
import com.placeprep.backend.repository.UserRepository;
import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Business logic layer for user registration and authentication.
 * {@code @Service} marks this class as a Spring-managed service bean, enabling dependency injection.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Constructor injection: Spring automatically supplies the repository and password encoder beans.
     */
    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user by hashing the plain-text password and assigning the STUDENT role by default.
     *
     * @param user the user to register (password must be plain text)
     * @return the saved user with generated id and hashed password
     */
    public User registerUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.STUDENT);
        return userRepository.save(user);
    }

    /**
     * Looks up a user by email address.
     *
     * @param email the email to search for
     * @return an {@code Optional} containing the user if found
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Validates login credentials by comparing the plain-text password against the stored BCrypt hash.
     *
     * @param email    the user's email
     * @param password the plain-text password to verify
     * @return an {@code Optional} containing the user if credentials are valid, empty otherwise
     */
    public Optional<User> validateUser(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(user -> passwordEncoder.matches(password, user.getPassword()));
    }
}
