package com.example.hms.repository;

import com.example.hms.entity.Role;
import com.example.hms.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Project Name : Hospital Management System
 * Module       : User Repository
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests database operations provided by UserRepository.
 * Verifies saving users, finding users by email, email
 * uniqueness and role updates.
 */

@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    // Test whether a user can be saved and retrieved using email
    @Test
    void shouldSaveAndFindUserByEmail() {

        userRepository.save(createUser("Test User", "repository.test@example.com"));

        Optional<User> result =
                userRepository.findByEmail("repository.test@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Test User");
        assertThat(result.get().getRole()).isEqualTo(Role.USER);
    }

    // Test whether the repository detects an existing email
    @Test
    void shouldReturnTrueWhenEmailExists() {

        userRepository.save(createUser("Existing User", "existing.user@example.com"));

        assertThat(userRepository.existsByEmail("existing.user@example.com"))
                .isTrue();
    }

    // Test whether the repository returns false for an unknown email
    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {

        assertThat(userRepository.existsByEmail("unknown.user@example.com"))
                .isFalse();
    }

    // Test whether searching for an unknown email returns an empty Optional
    @Test
    void shouldReturnEmptyWhenUserEmailDoesNotExist() {

        assertThat(userRepository.findByEmail("missing.user@example.com"))
                .isEmpty();
    }

    // Saving a user must assign a generated identifier
    @Test
    void shouldAssignGeneratedIdWhenUserIsSaved() {

        User saved = userRepository.saveAndFlush(
                createUser("Generated Id", "generated.id@example.com")
        );

        assertThat(saved.getId()).isNotNull();
    }

    // Existing users must be able to change role
    @Test
    void shouldUpdateUserRole() {

        User user = userRepository.saveAndFlush(
                createUser("Role User", "role.user@example.com")
        );

        user.setRole(Role.ADMIN);
        userRepository.saveAndFlush(user);

        User updated = userRepository.findByEmail("role.user@example.com")
                .orElseThrow();

        assertThat(updated.getRole()).isEqualTo(Role.ADMIN);
    }

    // The unique email constraint must reject duplicate registrations
    @Test
    void shouldRejectDuplicateEmail() {

        userRepository.saveAndFlush(
                createUser("First User", "duplicate@example.com")
        );

        User duplicate = createUser("Second User", "duplicate@example.com");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(duplicate)
        );
    }

    // Build a reusable sample user
    private User createUser(String name, String email) {

        return User.builder()
                .name(name)
                .email(email)
                .password("encodedPassword123")
                .role(Role.USER)
                .build();
    }
}
