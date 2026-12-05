package com.example.hms.service;

import com.example.hms.config.JwtService;
import com.example.hms.dto.LoginRequest;
import com.example.hms.dto.LoginResponse;
import com.example.hms.entity.Role;
import com.example.hms.entity.User;
import com.example.hms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Project Name : Hospital Management System
 * Module       : Authentication - Login
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests user login functionality in AuthService.
 * Verifies user lookup, password matching, email normalization
 * and JWT token generation for authenticated users.
 */

@ExtendWith(MockitoExtension.class)
class AuthLoginTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private LoginRequest loginRequest;
    private User existingUser;

    @BeforeEach
    void setUp() {

        loginRequest = new LoginRequest(
                "hemang@example.com",
                "password123"
        );

        existingUser = User.builder()
                .id(1L)
                .name("Hemang")
                .email("hemang@example.com")
                .password("encoded-password")
                .role(Role.USER)
                .build();
    }

    // A valid email and password must produce a successful login response
    @Test
    void shouldLoginUserSuccessfully() {

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("password123", "encoded-password"))
                .thenReturn(true);
        when(jwtService.generateToken("hemang@example.com"))
                .thenReturn("generated-jwt-token");

        LoginResponse response = authService.login(loginRequest);

        assertThat(response.message()).isEqualTo("Login successful");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Hemang");
        assertThat(response.email()).isEqualTo("hemang@example.com");
        assertThat(response.role()).isEqualTo(Role.USER);
        assertThat(response.token()).isEqualTo("generated-jwt-token");
    }

    // The entered password must be checked with the password encoder
    @Test
    void shouldVerifyPasswordUsingPasswordEncoder() {

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("password123", "encoded-password"))
                .thenReturn(true);
        when(jwtService.generateToken(anyString()))
                .thenReturn("generated-jwt-token");

        authService.login(loginRequest);

        verify(passwordEncoder).matches("password123", "encoded-password");
    }

    // An incorrect password must be rejected
    @Test
    void shouldRejectLoginWithIncorrectPassword() {

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("wrongpassword", "encoded-password"))
                .thenReturn(false);

        LoginRequest incorrectRequest = new LoginRequest(
                "hemang@example.com",
                "wrongpassword"
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(incorrectRequest)
        );

        assertThat(exception.getMessage())
                .isEqualTo("Invalid email or password");

        // No token may be issued for failed authentication
        verifyNoInteractions(jwtService);
    }

    // An unknown email must be rejected without checking the password
    @Test
    void shouldRejectLoginWhenEmailDoesNotExist() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        LoginRequest unknownRequest = new LoginRequest(
                "unknown@example.com",
                "password123"
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(unknownRequest)
        );

        assertThat(exception.getMessage())
                .isEqualTo("Invalid email or password");

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verifyNoInteractions(jwtService);
    }

    // Emails must be trimmed and lower-cased before lookup
    @Test
    void shouldNormalizeEmailBeforeSearchingUser() {

        LoginRequest request = new LoginRequest(
                "  HEMANG@EXAMPLE.COM  ",
                "password123"
        );

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("password123", "encoded-password"))
                .thenReturn(true);
        when(jwtService.generateToken("hemang@example.com"))
                .thenReturn("generated-jwt-token");

        authService.login(request);

        verify(userRepository).findByEmail("hemang@example.com");
    }

    // A JWT token must be generated for the authenticated user's email
    @Test
    void shouldGenerateJwtTokenForAuthenticatedUser() {

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("password123", "encoded-password"))
                .thenReturn(true);
        when(jwtService.generateToken("hemang@example.com"))
                .thenReturn("generated-jwt-token");

        authService.login(loginRequest);

        verify(jwtService).generateToken("hemang@example.com");
    }

    // Every response field must be populated correctly
    @Test
    void shouldReturnCorrectLoginResponse() {

        when(userRepository.findByEmail("hemang@example.com"))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("password123", "encoded-password"))
                .thenReturn(true);
        when(jwtService.generateToken("hemang@example.com"))
                .thenReturn("generated-jwt-token");

        LoginResponse response = authService.login(loginRequest);

        assertThat(response.message()).isEqualTo("Login successful");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Hemang");
        assertThat(response.email()).isEqualTo("hemang@example.com");
        assertThat(response.role()).isEqualTo(Role.USER);
        assertThat(response.token()).isEqualTo("generated-jwt-token");
    }
}
