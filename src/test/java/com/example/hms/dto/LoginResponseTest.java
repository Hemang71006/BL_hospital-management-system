package com.example.hms.dto;

import com.example.hms.entity.Role;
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
 * role type, JWT token exposure and equality contract.
 */

class LoginResponseTest {

    // All response fields, including the token, must be exposed
    @Test
    void shouldExposeAllFields() {

        LoginResponse response = response("generated-jwt-token");

        assertThat(response.message()).isEqualTo("Login successful");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Hemang");
        assertThat(response.email()).isEqualTo("hemang@example.com");
        assertThat(response.role()).isEqualTo(Role.USER);
        assertThat(response.token()).isEqualTo("generated-jwt-token");
    }

    // The response must expose exactly the intended fields
    @Test
    void shouldExposeExpectedRecordComponents() {

        assertThat(LoginResponse.class.getRecordComponents())
                .extracting(component -> component.getName())
                .containsExactly(
                        "message", "userId", "name", "email", "role", "token"
                );
    }

    // The role must be exposed as a strongly typed enum
    @Test
    void shouldExposeRoleAsEnum() {

        assertThat(response("token").role()).isInstanceOf(Role.class);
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

        LoginResponse first = response("token");
        LoginResponse second = response("token");

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    // Different tokens must make responses unequal
    @Test
    void responsesWithDifferentTokensAreNotEqual() {

        assertThat(response("token-one")).isNotEqualTo(response("token-two"));
    }

    // Null values must still be representable in the record
    @Test
    void shouldAllowNullFields() {

        LoginResponse response =
                new LoginResponse(null, null, null, null, null, null);

        assertThat(response.message()).isNull();
        assertThat(response.token()).isNull();
    }

    // Build a response with the supplied token
    private LoginResponse response(String token) {

        return new LoginResponse(
                "Login successful",
                1L,
                "Hemang",
                "hemang@example.com",
                Role.USER,
                token
        );
    }
}
