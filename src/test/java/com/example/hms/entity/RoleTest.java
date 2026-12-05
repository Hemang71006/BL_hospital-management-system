package com.example.hms.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Project Name : Hospital Management System
 * Module       : User Roles
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Verifies the supported application roles and their lookup behavior.
 */

class RoleTest {

    // Only the two intended roles should exist
    @Test
    void containsAdminAndUserRoles() {

        assertThat(Role.values())
                .containsExactly(Role.ADMIN, Role.USER);
    }

    // ADMIN must be resolvable by name
    @Test
    void valueOfAdminReturnsAdminRole() {

        assertThat(Role.valueOf("ADMIN")).isEqualTo(Role.ADMIN);
    }

    // USER must be resolvable by name
    @Test
    void valueOfUserReturnsUserRole() {

        assertThat(Role.valueOf("USER")).isEqualTo(Role.USER);
    }

    // Unknown role names must be rejected
    @Test
    void invalidRoleNameThrowsException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> Role.valueOf("DOCTOR")
        );
    }

    // Role names are used as Spring Security authorities
    @Test
    void roleNamesAreStable() {

        assertThat(Role.ADMIN.name()).isEqualTo("ADMIN");
        assertThat(Role.USER.name()).isEqualTo("USER");
    }
}
