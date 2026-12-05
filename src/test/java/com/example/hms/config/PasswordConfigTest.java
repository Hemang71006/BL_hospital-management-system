package com.example.hms.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Project Name : Hospital Management System
 * Module       : Password Security Configuration
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests the BCrypt password encoder created by PasswordConfig.
 * Verifies hashing, matching and salt generation.
 */

class PasswordConfigTest {

    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {

        // Build the encoder exactly as the application configuration does
        PasswordConfig passwordConfig = new PasswordConfig();
        passwordEncoder = passwordConfig.passwordEncoder();
    }

    // The configuration must expose a BCrypt encoder
    @Test
    void shouldCreateBCryptPasswordEncoder() {

        assertThat(passwordEncoder)
                .isInstanceOf(BCryptPasswordEncoder.class);
    }

    // Encoding must never return the original plain-text password
    @Test
    void shouldEncodePassword() {

        String rawPassword = "password123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertThat(encodedPassword).isNotNull();
        assertThat(encodedPassword).isNotEqualTo(rawPassword);
    }

    // The encoded hash must verify the original password
    @Test
    void shouldMatchCorrectPassword() {

        String encodedPassword = passwordEncoder.encode("password123");

        assertThat(passwordEncoder.matches("password123", encodedPassword))
                .isTrue();
    }

    // A wrong password must not match the stored hash
    @Test
    void shouldNotMatchIncorrectPassword() {

        String encodedPassword = passwordEncoder.encode("password123");

        assertThat(passwordEncoder.matches("wrongpassword", encodedPassword))
                .isFalse();
    }

    // BCrypt uses a random salt, so repeated hashes must differ
    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        String firstHash = passwordEncoder.encode("password123");
        String secondHash = passwordEncoder.encode("password123");

        assertThat(firstHash).isNotEqualTo(secondHash);
        assertThat(passwordEncoder.matches("password123", firstHash)).isTrue();
        assertThat(passwordEncoder.matches("password123", secondHash)).isTrue();
    }

    // An empty raw password must not authenticate against a real hash
    @Test
    void shouldRejectEmptyPasswordAgainstStoredHash() {

        String encodedPassword = passwordEncoder.encode("password123");

        assertThat(passwordEncoder.matches("", encodedPassword)).isFalse();
    }
}
