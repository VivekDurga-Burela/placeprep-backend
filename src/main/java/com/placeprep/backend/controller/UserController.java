package com.placeprep.backend.controller;

import com.placeprep.backend.config.JwtUtil;
import com.placeprep.backend.dto.AuthRequest;
import com.placeprep.backend.dto.AuthResponse;
import com.placeprep.backend.model.User;
import com.placeprep.backend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing user registration and login endpoints.
 * {@code @RestController} combines {@code @Controller} and {@code @ResponseBody} — return values are serialized to JSON.
 * {@code @RequestMapping("/api/users")} sets the base URL prefix for all handler methods in this class.
 * {@code @CrossOrigin(origins = "*")} allows requests from any frontend origin during development.
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * Constructor injection: Spring supplies the service and JWT utility beans.
     */
    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Registers a new user account.
     * {@code @PostMapping("/register")} maps HTTP POST /api/users/register to this method.
     * {@code @RequestBody} deserializes the incoming JSON body into a {@link User} object.
     *
     * @param user the registration payload (name, email, password)
     * @return the saved user without the password field (excluded via {@code @JsonIgnore})
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            User savedUser = userService.registerUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    /**
     * Authenticates a user and returns a JWT token on success.
     * {@code @PostMapping("/login")} maps HTTP POST /api/users/login to this method.
     * {@code @RequestBody} deserializes the incoming JSON body into an {@link AuthRequest}.
     *
     * @param authRequest the login credentials (email and password)
     * @return an {@link AuthResponse} with the JWT token and user details, or 401 if credentials are invalid
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        return userService.validateUser(authRequest.getEmail(), authRequest.getPassword())
                .map(user -> {
                    String token = jwtUtil.generateToken(user.getEmail());
                    AuthResponse response = new AuthResponse(
                            token,
                            user.getName(),
                            user.getEmail(),
                            user.getRole().name()
                    );
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
