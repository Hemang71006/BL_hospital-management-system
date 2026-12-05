package com.example.hms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Project Name : Hospital Management System
 * Module       : User Entity
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Verifies the User entity's accessors and its JPA table,
 * email uniqueness and role persistence mappings.
 */

class UserTest {

    // Builder must copy every user attribute
    @Test
    void builderPopulatesAllFields() {

        User user = User.builder()
                .id(1L)
                .name("Hemang")
                .email("hemang@example.com")
                .password("encoded-password")
                .role(Role.USER)
                .build();

        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getName()).isEqualTo("Hemang");
        assertThat(user.getEmail()).isEqualTo("hemang@example.com");
        assertThat(user.getPassword()).isEqualTo("encoded-password");
        assertThat(user.getRole()).isEqualTo(Role.USER);
    }

    // Setters must allow profile and role updates
    @Test
    void settersUpdateAllFields() {

        User user = new User();

        user.setId(2L);
        user.setName("Admin");
        user.setEmail("admin@example.com");
        user.setPassword("encoded-admin-password");
        user.setRole(Role.ADMIN);

        assertThat(user.getId()).isEqualTo(2L);
        assertThat(user.getName()).isEqualTo("Admin");
        assertThat(user.getEmail()).isEqualTo("admin@example.com");
        assertThat(user.getPassword()).isEqualTo("encoded-admin-password");
        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
    }

    // JPA requires a no-argument constructor for entity instantiation
    @Test
    void noArgsConstructorCreatesEmptyEntity() {

        User user = new User();

        assertThat(user.getId()).isNull();
        assertThat(user.getEmail()).isNull();
    }

    // The all-argument constructor must populate every field
    @Test
    void allArgsConstructorPopulatesAllFields() {

        User user = new User(
                3L, "Third User", "third@example.com",
                "encoded-password", Role.USER
        );

        assertThat(user.getId()).isEqualTo(3L);
        assertThat(user.getEmail()).isEqualTo("third@example.com");
        assertThat(user.getRole()).isEqualTo(Role.USER);
    }

    // Email must be stored as a unique, non-null column
    @Test
    void emailColumnIsUniqueAndRequired() throws Exception {

        Field email = User.class.getDeclaredField("email");
        Column column = email.getAnnotation(Column.class);

        assertThat(column.nullable()).isFalse();
        assertThat(column.unique()).isTrue();
        assertThat(column.length()).isEqualTo(150);
    }

    // Roles must be persisted as readable strings, not ordinals
    @Test
    void roleUsesEnumStringMapping() throws Exception {

        Field role = User.class.getDeclaredField("role");
        Enumerated enumerated = role.getAnnotation(Enumerated.class);

        assertThat(enumerated).isNotNull();
        assertThat(enumerated.value()).isEqualTo(EnumType.STRING);
    }

    // The entity must map to the users table
    @Test
    void tableMappingIsUsers() {

        assertThat(User.class.getAnnotation(Table.class).name())
                .isEqualTo("users");
    }
}
