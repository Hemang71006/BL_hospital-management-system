package com.example.hms.controller;

import com.example.hms.dto.LoginRequest;
import com.example.hms.dto.LoginResponse;
import com.example.hms.dto.RegisterRequest;
import com.example.hms.dto.RegisterResponse;
import com.example.hms.entity.Role;
import com.example.hms.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Project Name : Hospital Management System
 * Module       : Authentication - Controller
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests the registration and login endpoints with a standalone
 * MockMvc setup. Verifies request validation, status codes,
 * role serialization, token exposure and service delegation.
 */

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        // Enable real bean validation for @Valid request bodies
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthController(authService))
                .setValidator(validator)
                .build();
    }

    // A valid registration must return 201 and the created user
    @Test
    void shouldRegisterUser() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(new RegisterResponse(
                        "Registration successful",
                        1L,
                        "Hemang",
                        "hemang@example.com",
                        Role.USER
                ));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRegisterJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.email").value("hemang@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(authService).register(any(RegisterRequest.class));
    }

    // Blank registration names must be rejected
    @Test
    void shouldRejectBlankRegistrationName() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "hemang@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    // Malformed registration emails must be rejected
    @Test
    void shouldRejectInvalidRegistrationEmail() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Hemang",
                                  "email": "invalid-email",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    // Short registration passwords must be rejected
    @Test
    void shouldRejectShortRegistrationPassword() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Hemang",
                                  "email": "hemang@example.com",
                                  "password": "short"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    // A valid login must return 200, the user and a JWT token
    @Test
    void shouldLoginUser() throws Exception {

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(new LoginResponse(
                        "Login successful",
                        1L,
                        "Hemang",
                        "hemang@example.com",
                        Role.USER,
                        "generated-jwt-token"
                ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validLoginJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.email").value("hemang@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.token").value("generated-jwt-token"));

        verify(authService).login(any(LoginRequest.class));
    }

    // A malformed login email must be rejected before the service call
    @Test
    void shouldRejectInvalidLoginEmail() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "invalid-email",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    // A blank login password must be rejected before the service call
    @Test
    void shouldRejectBlankLoginPassword() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "hemang@example.com",
                                  "password": " "
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    // Invalid credentials raised by the service must surface to the caller
    @Test
    void shouldPropagateInvalidCredentials() {

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new IllegalArgumentException("Invalid email or password"));

        Exception exception = assertThrows(
                Exception.class,
                () -> mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validLoginJson()))
        );

        assertThat(exception).hasMessageContaining("Invalid email or password");
    }

    // Reusable valid registration payload
    private String validRegisterJson() {

        return """
                {
                  "name": "Hemang",
                  "email": "hemang@example.com",
                  "password": "password123"
                }
                """;
    }

    // Reusable valid login payload
    private String validLoginJson() {

        return """
                {
                  "email": "hemang@example.com",
                  "password": "password123"
                }
                """;
    }
}
