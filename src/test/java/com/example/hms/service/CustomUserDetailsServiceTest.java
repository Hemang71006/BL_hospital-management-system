package com.example.hms.service;

import com.example.hms.entity.Role;
import com.example.hms.entity.User;
import com.example.hms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * Project Name : Hospital Management System
 * Module       : JWT Security
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests loading registered users for Spring Security.
 * Verifies username, password, role mapping, account flags
 * and missing-user handling.
 */

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    private User existingUser;

    @BeforeEach
    void setUp() {

        existingUser = User.builder()
                .id(1L)
                .name("Hemang")
                .email("hemang@example.com")
                .password("encoded-password")
                .role(Role.USER)
                .build();
    }

    // An existing user must be loaded successfully
    @Test
    void shouldLoadExistingUserSuccessfully() {

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));

        UserDetails userDetails =
                userDetailsService.loadUserByUsername("hemang@example.com");

        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername())
                .isEqualTo("hemang@example.com");
    }

    // The email address must be used as the Spring Security username
    @Test
    void shouldReturnCorrectUsername() {

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));

        UserDetails userDetails =
                userDetailsService.loadUserByUsername("hemang@example.com");

        assertThat(userDetails.getUsername())
                .isEqualTo(existingUser.getEmail());
    }

    // The encoded password and role must be carried into user details
    @Test
    void shouldReturnCorrectPasswordAndRole() {

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));

        UserDetails userDetails =
                userDetailsService.loadUserByUsername("hemang@example.com");

        assertThat(userDetails.getPassword())
                .isEqualTo("encoded-password");
        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_USER");
    }

    // Admin users must receive the ROLE_ADMIN authority
    @Test
    void shouldMapAdminRoleToRoleAdmin() {

        User admin = User.builder()
                .id(2L)
                .name("Admin")
                .email("admin@example.com")
                .password("encoded-admin-password")
                .role(Role.ADMIN)
                .build();

        when(userRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.of(admin));

        UserDetails userDetails =
                userDetailsService.loadUserByUsername("admin@example.com");

        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ADMIN");
    }

    // Loaded accounts must be enabled and non-expired
    @Test
    void shouldReturnEnabledAccountFlags() {

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));

        UserDetails userDetails =
                userDetailsService.loadUserByUsername("hemang@example.com");

        assertThat(userDetails.isEnabled()).isTrue();
        assertThat(userDetails.isAccountNonExpired()).isTrue();
        assertThat(userDetails.isAccountNonLocked()).isTrue();
        assertThat(userDetails.isCredentialsNonExpired()).isTrue();
    }

    // Unknown emails must raise UsernameNotFoundException
    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("unknown@example.com")
        );

        assertThat(exception.getMessage()).isEqualTo("User not found");
    }
}
