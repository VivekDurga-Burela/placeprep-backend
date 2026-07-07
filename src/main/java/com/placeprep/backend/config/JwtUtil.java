package com.placeprep.backend.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Utility class for creating and validating JSON Web Tokens (JWT).
 * {@code @Component} registers this class as a Spring bean so it can be injected into filters and controllers.
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * Builds the HMAC-SHA signing key from the configured secret string.
     *
     * @return a {@code SecretKey} used to sign and verify JWTs
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Creates a signed JWT for the given email with a 24-hour expiry.
     *
     * @param email the subject (user identity) embedded in the token
     * @return a compact, signed JWT string
     */
    public String generateToken(String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Parses the JWT and returns all claims (payload data) embedded in the token.
     *
     * @param token the JWT string
     * @return the parsed {@code Claims} object
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Reads the email (subject) claim from a JWT.
     *
     * @param token the JWT string
     * @return the email stored in the token's subject field
     */
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Checks whether the token belongs to the given email and has not expired.
     *
     * @param token the JWT string
     * @param email the email to compare against the token subject
     * @return {@code true} if the token is valid for this email, {@code false} otherwise
     */
    public boolean validateToken(String token, String email) {
        String tokenEmail = extractEmail(token);
        return tokenEmail.equals(email) && !extractAllClaims(token).getExpiration().before(new Date());
    }
}
