package com.example.hms.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Project Name : Hospital Management System
 * Module       : Patient Management - DTO Validation
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Verifies the bean-validation rules declared on PatientDto.
 * Covers required fields, string limits and the age boundary.
 */

class PatientDtoTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {

        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {

        validatorFactory.close();
    }

    // A fully populated patient must pass validation
    @Test
    void validPatientHasNoViolations() {

        assertThat(violations(validPatient())).isEmpty();
    }

    // A blank patient name must be rejected
    @Test
    void blankNameIsRejected() {

        PatientDto dto = new PatientDto(
                null, "   ", 35, "Male", "Fever", "Chennai", "9876543210"
        );

        assertThat(messages(violations(dto)))
                .contains("Patient name is required");
    }

    // Age is mandatory and must not be null
    @Test
    void nullAgeIsRejected() {

        PatientDto dto = new PatientDto(
                null, "Test Patient", null, "Male", "Fever", "Chennai", "9876543210"
        );

        assertThat(messages(violations(dto)))
                .contains("Age is required");
    }

    // Negative ages must be rejected
    @Test
    void negativeAgeIsRejected() {

        PatientDto dto = new PatientDto(
                null, "Test Patient", -1, "Male", "Fever", "Chennai", "9876543210"
        );

        assertThat(messages(violations(dto)))
                .contains("Age cannot be negative");
    }

    // Ages above the supported maximum must be rejected
    @Test
    void ageAboveMaximumIsRejected() {

        PatientDto dto = new PatientDto(
                null, "Test Patient", 121, "Male", "Fever", "Chennai", "9876543210"
        );

        assertThat(messages(violations(dto)))
                .contains("Age cannot exceed 120");
    }

    // The boundary age of 120 must still be accepted
    @Test
    void ageAtMaximumIsAccepted() {

        PatientDto dto = new PatientDto(
                null, "Test Patient", 120, "Male", "Fever", "Chennai", "9876543210"
        );

        assertThat(violations(dto)).isEmpty();
    }

    // Names longer than 100 characters must be rejected
    @Test
    void overlyLongNameIsRejected() {

        PatientDto dto = new PatientDto(
                null, "A".repeat(101), 35, "Male", "Fever", "Chennai", "9876543210"
        );

        assertThat(messages(violations(dto)))
                .contains("Name cannot exceed 100 characters");
    }

    // Phone numbers longer than 15 characters must be rejected
    @Test
    void overlyLongPhoneNumberIsRejected() {

        PatientDto dto = new PatientDto(
                null, "Test Patient", 35, "Male", "Fever", "Chennai", "1".repeat(16)
        );

        assertThat(messages(violations(dto)))
                .contains("Phone number cannot exceed 15 characters");
    }

    // Every required text field must be validated
    @Test
    void blankRequiredFieldsAreRejected() {

        PatientDto dto = new PatientDto(
                null, "", 35, "", "", "", ""
        );

        assertThat(messages(violations(dto))).contains(
                "Patient name is required",
                "Gender is required",
                "Disease is required",
                "Address is required",
                "Phone number is required"
        );
    }

    // Build a valid patient payload for positive tests
    private PatientDto validPatient() {

        return new PatientDto(
                null, "Test Patient", 35, "Male",
                "Fever", "Chennai", "9876543210"
        );
    }

    // Extract validation violations for a DTO
    private Set<ConstraintViolation<PatientDto>> violations(PatientDto dto) {

        return validator.validate(dto);
    }

    // Extract only the validation messages
    private Set<String> messages(Set<ConstraintViolation<PatientDto>> violations) {

        return violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(java.util.stream.Collectors.toSet());
    }
}
