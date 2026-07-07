package com.placeprep.backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * JPA entity representing an application user stored in the database.
 * {@code @Entity} marks this class as a persistent domain object managed by JPA/Hibernate.
 * {@code @Table(name = "users")} maps this entity to the {@code users} table in MySQL.
 * {@code @Data} is a Lombok annotation that generates getters, setters, toString, equals, and hashCode.
 */
@Entity
@Table(name = "users")
@Data
public class User {

    /**
     * {@code @Id} designates the primary key field for this entity.
     * {@code @GeneratedValue(strategy = IDENTITY)} lets the database auto-increment the id on insert.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** {@code @Column} maps this field to a database column; optional attributes control constraints. */
    @Column(nullable = false)
    private String name;

    /** {@code unique = true} enforces a unique constraint on the email column at the database level. */
    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Password is stored as a BCrypt hash, never returned in API responses.
     * {@code @JsonProperty(access = WRITE_ONLY)} allows deserialization but prevents serialization.
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    /**
     * {@code @Enumerated(EnumType.STRING)} stores the enum value as its name (e.g. "STUDENT") in the database.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
}
