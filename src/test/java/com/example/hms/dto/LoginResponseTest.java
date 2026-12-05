package com.example.hms.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Project Name : Hospital Management System
 * Module       : Authentication - Login Response
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Verifies the login response record's field accessors,
 * record shape and value-based equality contract.
 */

class LoginResponseTest {

    // All response fields must be exposed unchanged
    @Test
    void shouldExposeAllFields() {

        LoginResponse response = response("USER");

        assertThat(response.message()).isEqualTo("Login successful");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Hemang");
        assertThat(response.email()).isEqualTo("hemang@example.com");
        assertThat(response.role()).isEqualTo("USER");
    }

    // The response must expose exactly the intended fields
    @Test
    void shouldExposeExpectedRecordComponents() {

        assertThat(LoginResponse.class.getRecordComponents())
                .extracting(component -> component.getName())
                .containsExactly(
                        "message", "userId", "name", "email", "role"
                );
    }

    // The response must never expose a password
    @Test
    void shouldNotContainPasswordField() {

        assertThat(LoginResponse.class.getRecordComponents())
                .extracting(component -> component.getName())
                .doesNotContain("password");
    }

    // Records with identical values must be equal
    @Test
    void equalResponsesHaveSameHashCode() {

        LoginResponse first = response("USER");
        LoginResponse second = response("USER");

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

        LoginResponse response =
                new LoginResponse(null, null, null, null, null);

        assertThat(response.message()).isNull();
        assertThat(response.userId()).isNull();
        assertThat(response.role()).isNull();
    }

    // Build a response with the supplied role
    private LoginResponse response(String role) {

        return new LoginResponse(
                "Login successful",
                1L,
                "Hemang",
                "hemang@example.com",
                role
        );
    }
}
