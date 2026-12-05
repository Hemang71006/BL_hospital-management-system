package com.example.hms.dto;

import com.example.hms.entity.Role;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Project Name : Hospital Management System
 * Module       : Authentication - Registration Response
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Verifies the registration response record's field accessors,
 * role type and value-based equality contract.
 */

class RegisterResponseTest {

    // All response fields must be exposed unchanged
    @Test
    void shouldExposeAllFields() {

        RegisterResponse response = response(Role.USER);

        assertThat(response.message()).isEqualTo("Registration successful");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Hemang");
        assertThat(response.email()).isEqualTo("hemang@example.com");
        assertThat(response.role()).isEqualTo(Role.USER);
    }

    // The role must be exposed as a strongly typed enum
    @Test
    void shouldExposeRoleAsEnum() {

        RegisterResponse response = response(Role.ADMIN);

        assertThat(response.role()).isInstanceOf(Role.class);
        assertThat(response.role()).isEqualTo(Role.ADMIN);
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

        RegisterResponse first = response(Role.USER);
        RegisterResponse second = response(Role.USER);

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    // Different roles must make responses unequal
    @Test
    void responsesWithDifferentRolesAreNotEqual() {

        assertThat(response(Role.USER)).isNotEqualTo(response(Role.ADMIN));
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
    private RegisterResponse response(Role role) {

        return new RegisterResponse(
                "Registration successful",
                1L,
                "Hemang",
                "hemang@example.com",
                role
        );
    }
}
