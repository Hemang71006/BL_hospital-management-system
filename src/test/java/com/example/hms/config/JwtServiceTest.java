package com.example.hms.config;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Project Name : Hospital Management System
 * Module       : JWT Security
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests JWT token generation, username extraction, signature
 * validation, expiration handling and malformed token rejection.
 */

class JwtServiceTest {

    private static final String SECRET = encodeSecret(
            "01234567890123456789012345678901"
    );

    private static final String OTHER_SECRET = encodeSecret(
            "abcdefghijklmnopqrstuvwxyz123456"
    );

    private JwtService jwtService;

    @BeforeEach
    void setUp() {

        jwtService = new JwtService();

        // Inject deterministic test configuration
        ReflectionTestUtils.setField(jwtService, "secret", SECRET);
        ReflectionTestUtils.setField(jwtService, "expiration", 60000L);
    }

    // A token must be generated for a valid email
    @Test
    void shouldGenerateJwtToken() {

        String token = jwtService.generateToken("hemang@example.com");

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3);
    }

    // The subject must be readable from the token
    @Test
    void shouldExtractUsernameFromToken() {

        String token = jwtService.generateToken("hemang@example.com");

        assertThat(jwtService.extractUsername(token))
                .isEqualTo("hemang@example.com");
    }

    // A valid token must match the same user
    @Test
    void shouldAcceptValidTokenForCorrectUser() {

        String token = jwtService.generateToken("hemang@example.com");

        assertThat(jwtService.isTokenValid(token, userDetails("hemang@example.com")))
                .isTrue();
    }

    // A token must not be valid for a different user
    @Test
    void shouldRejectTokenForDifferentUser() {

        String token = jwtService.generateToken("hemang@example.com");

        assertThat(jwtService.isTokenValid(token, userDetails("other@example.com")))
                .isFalse();
    }

    // Expired tokens must be rejected while parsing
    @Test
    void shouldRejectExpiredToken() {

        ReflectionTestUtils.setField(jwtService, "expiration", -1000L);

        String token = jwtService.generateToken("hemang@example.com");

        assertThrows(
                ExpiredJwtException.class,
                () -> jwtService.isTokenValid(
                        token, userDetails("hemang@example.com"))
        );
    }

    // Malformed token strings must be rejected
    @Test
    void shouldRejectMalformedToken() {

        assertThrows(
                JwtException.class,
                () -> jwtService.extractUsername("not-a-valid-jwt")
        );
    }

    // Tokens signed with another secret must fail signature validation
    @Test
    void shouldRejectTokenSignedWithDifferentSecret() {

        JwtService otherService = new JwtService();
        ReflectionTestUtils.setField(otherService, "secret", OTHER_SECRET);
        ReflectionTestUtils.setField(otherService, "expiration", 60000L);

        String foreignToken = otherService.generateToken("hemang@example.com");

        assertThrows(
                JwtException.class,
                () -> jwtService.extractUsername(foreignToken)
        );
    }

    // Build matching Spring Security user details
    private UserDetails userDetails(String email) {

        return User.withUsername(email)
                .password("encoded-password")
                .roles("USER")
                .build();
    }

    // Base64-encode a secret so it matches the application configuration
    private static String encodeSecret(String secret) {

        return Base64.getEncoder().encodeToString(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }
}
