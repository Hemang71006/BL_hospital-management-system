package com.example.hms.controller;

import com.example.hms.dto.PatientDto;
import com.example.hms.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Project Name : Hospital Management System
 * Module       : Patient Management - Controller
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests the patient REST endpoints with a standalone MockMvc setup.
 * Verifies status codes, JSON responses, validation failures and
 * delegation to the patient service.
 */

@ExtendWith(MockitoExtension.class)
class PatientControllerTest {

    @Mock
    private PatientService patientService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        // Use the real bean validator so @Valid request bodies are enforced
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new PatientController(patientService))
                .setValidator(validator)
                .build();
    }

    // POST /api/patients must create a patient and return 201
    @Test
    void shouldCreatePatient() throws Exception {

        when(patientService.addPatient(any(PatientDto.class)))
                .thenReturn(patientDto(1L, "Test Patient", 35));

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPatientJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Patient"))
                .andExpect(jsonPath("$.age").value(35));

        verify(patientService).addPatient(any(PatientDto.class));
    }

    // GET /api/patients must return every patient
    @Test
    void shouldReturnAllPatients() throws Exception {

        when(patientService.getAllPatients()).thenReturn(List.of(
                patientDto(1L, "First Patient", 30),
                patientDto(2L, "Second Patient", 40)
        ));

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("First Patient"))
                .andExpect(jsonPath("$[1].name").value("Second Patient"));
    }

    // GET /api/patients must return an empty array when no data exists
    @Test
    void shouldReturnEmptyPatientList() throws Exception {

        when(patientService.getAllPatients()).thenReturn(List.of());

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    // GET /api/patients/{id} must return the matching patient
    @Test
    void shouldReturnPatientById() throws Exception {

        when(patientService.getPatientById(1L))
                .thenReturn(patientDto(1L, "Test Patient", 35));

        mockMvc.perform(get("/api/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.disease").value("Fever"));

        verify(patientService).getPatientById(1L);
    }

    // PUT /api/patients/{id} must return the updated patient
    @Test
    void shouldUpdatePatient() throws Exception {

        when(patientService.updatePatient(eq(1L), any(PatientDto.class)))
                .thenReturn(patientDto(1L, "Updated Patient", 40));

        mockMvc.perform(put("/api/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPatientJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Patient"))
                .andExpect(jsonPath("$.age").value(40));
    }

    // DELETE /api/patients/{id} must return 204 with no body
    @Test
    void shouldDeletePatient() throws Exception {

        mockMvc.perform(delete("/api/patients/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(patientService).deletePatient(1L);
    }

    // Invalid request bodies must be rejected before reaching the service
    @Test
    void shouldRejectInvalidPatient() throws Exception {

        String invalidJson = """
                {
                  "name": "",
                  "age": 200,
                  "gender": "",
                  "disease": "",
                  "address": "",
                  "phoneNumber": ""
                }
                """;

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(patientService);
    }

    // Reusable valid request payload
    private String validPatientJson() {

        return """
                {
                  "name": "Test Patient",
                  "age": 35,
                  "gender": "Male",
                  "disease": "Fever",
                  "address": "Chennai",
                  "phoneNumber": "9876543210"
                }
                """;
    }

    // Build a response DTO for mocked service calls
    private PatientDto patientDto(Long id, String name, Integer age) {

        return new PatientDto(
                id, name, age, "Male", "Fever", "Chennai", "9876543210"
        );
    }
}
