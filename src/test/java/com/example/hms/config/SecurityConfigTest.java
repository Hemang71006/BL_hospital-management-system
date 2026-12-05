package com.example.hms.config;

import com.example.hms.dto.RegisterRequest;
import com.example.hms.service.AuthService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Project Name : Hospital Management System
 * Module       : JWT Security
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Integration tests for the security filter chain.
 * Verifies public endpoints, protected patient endpoints,
 * missing/invalid JWT rejection and valid JWT authentication.
 */

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    // Protected endpoints must reject anonymous requests
    @Test
    void shouldRejectPatientsRequestWithoutToken() throws Exception {

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isUnauthorized());
    }

    // A malformed bearer token must not grant access
    @Test
    void shouldRejectPatientsRequestWithInvalidToken() throws Exception {

        mockMvc.perform(get("/api/patients")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    // An authenticated principal must be allowed to read patients
    @Test
    @WithMockUser(username = "hemang@example.com", roles = "USER")
    void shouldAllowPatientsRequestForAuthenticatedUser() throws Exception {

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk());
    }

    // An authenticated principal must be allowed to create patients
    @Test
    @WithMockUser(username = "hemang@example.com", roles = "USER")
    void shouldAllowPatientCreationForAuthenticatedUser() throws Exception {

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPatientJson()))
                .andExpect(status().isCreated());
    }

    // Registration must stay reachable without authentication
    @Test
    void shouldAllowPublicRegistration() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("security.register@example.com")))
                .andExpect(status().isCreated());
    }

    // Login must stay reachable without authentication and return a token
    @Test
    void shouldAllowPublicLogin() throws Exception {

        registerUser("security.login@example.com");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("security.login@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    // Invalid registration payloads must fail validation, not authentication
    @Test
    void shouldRejectInvalidRegistrationPayload() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "invalid-email",
                                  "password": "short"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    // Unlisted endpoints remain public and are handled by the dispatcher
    @Test
    void shouldAllowUnknownPublicEndpoint() throws Exception {

        mockMvc.perform(get("/api/public/health"))
                .andExpect(status().isNotFound());
    }

    // A real token produced by login must authenticate protected requests
    @Test
    void shouldAuthenticateWithValidJwtToken() throws Exception {

        registerUser("security.jwt@example.com");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("security.jwt@example.com")))
                .andExpect(status().isOk())
                .andReturn();

        String token = JsonPath.read(
                loginResult.getResponse().getContentAsString(), "$.token"
        );

        mockMvc.perform(get("/api/patients")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    // Create a user directly through the service for login scenarios
    private void registerUser(String email) {

        authService.register(new RegisterRequest(
                "Security User", email, "password123"
        ));
    }

    // Reusable registration payload
    private String registerJson(String email) {

        return """
                {
                  "name": "Security User",
                  "email": "%s",
                  "password": "password123"
                }
                """.formatted(email);
    }

    // Reusable login payload
    private String loginJson(String email) {

        return """
                {
                  "email": "%s",
                  "password": "password123"
                }
                """.formatted(email);
    }

    // Reusable valid patient payload
    private String validPatientJson() {

        return """
                {
                  "name": "Security Patient",
                  "age": 30,
                  "gender": "Male",
                  "disease": "Fever",
                  "address": "Chennai",
                  "phoneNumber": "9876543210"
                }
                """;
    }
}
