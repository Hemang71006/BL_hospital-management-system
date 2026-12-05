package com.example.hms.service;

import com.example.hms.config.JwtService;
import com.example.hms.dto.RegisterRequest;
import com.example.hms.dto.RegisterResponse;
import com.example.hms.entity.Role;
import com.example.hms.entity.User;
import com.example.hms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Project Name : Hospital Management System
 * Module       : Authentication - Registration
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests user registration functionality in AuthService.
 * Verifies password encoding, default role assignment,
 * email normalization and duplicate email prevention.
 */

@ExtendWith(MockitoExtension.class)
class AuthRegistrationTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private User savedUser;

    @BeforeEach
    void setUp() {

        registerRequest = new RegisterRequest(
                "Hemang",
                "hemang@example.com",
                "password123"
        );

        savedUser = User.builder()
                .id(1L)
                .name("Hemang")
                .email("hemang@example.com")
                .password("encoded-password")
                .role(Role.USER)
                .build();
    }

    // A new user must be persisted and returned in the response
    @Test
    void shouldRegisterUserSuccessfully() {

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        RegisterResponse response = authService.register(registerRequest);

        assertThat(response.message()).isEqualTo("Registration successful");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Hemang");
        assertThat(response.email()).isEqualTo("hemang@example.com");
        assertThat(response.role()).isEqualTo(Role.USER);

        verify(userRepository).save(any(User.class));
    }

    // The plain-text password must never be stored
    @Test
    void shouldEncodePasswordBeforeSavingUser() {

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        authService.register(registerRequest);

        verify(userRepository).save(userCaptor.capture());

        assertThat(userCaptor.getValue().getPassword())
                .isEqualTo("encoded-password");
        verify(passwordEncoder).encode("password123");
    }

    // New accounts must receive the default USER role
    @Test
    void shouldAssignDefaultUserRole() {

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        authService.register(registerRequest);

        verify(userRepository).save(userCaptor.capture());

        assertThat(userCaptor.getValue().getRole()).isEqualTo(Role.USER);
    }

    // Name and email must be normalized before saving
    @Test
    void shouldNormalizeEmailBeforeSaving() {

        RegisterRequest request = new RegisterRequest(
                " Hemang ",
                "  HEMANG@EXAMPLE.COM  ",
                "password123"
        );

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        authService.register(request);

        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();

        assertThat(capturedUser.getName()).isEqualTo("Hemang");
        assertThat(capturedUser.getEmail()).isEqualTo("hemang@example.com");
    }

    // An already registered email must be rejected
    @Test
    void shouldRejectDuplicateEmail() {

        when(userRepository.existsByEmail("hemang@example.com"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(registerRequest)
        );

        assertThat(exception.getMessage())
                .isEqualTo("Email is already registered");

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    // Every response field must be populated correctly
    @Test
    void shouldReturnCorrectRegistrationResponse() {

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        RegisterResponse response = authService.register(registerRequest);

        assertThat(response.message()).isEqualTo("Registration successful");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Hemang");
        assertThat(response.email()).isEqualTo("hemang@example.com");
        assertThat(response.role()).isEqualTo(Role.USER);
    }
}
