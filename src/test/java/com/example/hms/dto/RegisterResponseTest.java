package com.example.hms.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Project Name : Hospital Management System
 * Module       : Authentication - Registration Response
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Verifies the registration response record's field accessors
 * and value-based equality contract.
 */

class RegisterResponseTest {

    // All response fields must be exposed unchanged
    @Test
    void shouldExposeAllFields() {

        RegisterResponse response = new RegisterResponse(
                "User registered successfully",
                1L,
                "Hemang",
                "hemang@example.com",
                "USER"
        );

        assertThat(response.message())
                .isEqualTo("User registered successfully");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Hemang");
        assertThat(response.email()).isEqualTo("hemang@example.com");
        assertThat(response.role()).isEqualTo("USER");
    }

    // The response must never expose a password field
    @Test
    void shouldNotContainPasswordField() {

        assertThat(RegisterResponse.class.getRecordComponents())
                .extracting(component -> component.getName())
                .doesNotContain("password");
    }

    // Records with identical values must be equal
    @Test
    void equalResponsesHaveSameHashCode() {

        RegisterResponse first = response("USER");
        RegisterResponse second = response("USER");

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    // Different roles must make responses unequal
    @Test
    void responsesWithDifferentRolesAreNotEqual() {

        assertThat(response("USER")).isNotEqualTo(response("ADMIN"));
    }

    // Null values must still be representable in the record
    @Test
    void shouldAllowNullFields() {

        RegisterResponse response =
                new RegisterResponse(null, null, null, null, null);

        assertThat(response.message()).isNull();
        assertThat(response.userId()).isNull();
        assertThat(response.role()).isNull();
    }

    // Build a response with the supplied role
    private RegisterResponse response(String role) {

        return new RegisterResponse(
                "User registered successfully",
                1L,
                "Hemang",
                "hemang@example.com",
                role
        );
    }
}
