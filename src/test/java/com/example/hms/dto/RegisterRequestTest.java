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
 * Module       : Authentication - Registration DTO
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Verifies the bean-validation rules declared on RegisterRequest,
 * including required fields, email format and password length.
 */

class RegisterRequestTest {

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

    // A complete registration request must pass validation
    @Test
    void validRequestHasNoViolations() {

        assertThat(violations(validRequest())).isEmpty();
    }

    // A blank name must be rejected
    @Test
    void blankNameIsRejected() {

        RegisterRequest request =
                new RegisterRequest("   ", "hemang@example.com", "password123");

        assertThat(messages(violations(request))).contains("Name is required");
    }

    // Names longer than 100 characters must be rejected
    @Test
    void overlyLongNameIsRejected() {

        RegisterRequest request =
                new RegisterRequest("A".repeat(101), "hemang@example.com", "password123");

        assertThat(messages(violations(request)))
                .contains("Name cannot exceed 100 characters");
    }

    // A blank email must be rejected
    @Test
    void blankEmailIsRejected() {

        RegisterRequest request =
                new RegisterRequest("Hemang", "  ", "password123");

        assertThat(messages(violations(request))).contains("Email is required");
    }

    // A malformed email must be rejected
    @Test
    void invalidEmailIsRejected() {

        RegisterRequest request =
                new RegisterRequest("Hemang", "not-an-email", "password123");

        assertThat(messages(violations(request)))
                .contains("Enter a valid email address");
    }

    // A blank password must be rejected
    @Test
    void blankPasswordIsRejected() {

        RegisterRequest request =
                new RegisterRequest("Hemang", "hemang@example.com", "");

        assertThat(messages(violations(request))).contains("Password is required");
    }

    // Passwords shorter than eight characters must be rejected
    @Test
    void shortPasswordIsRejected() {

        RegisterRequest request =
                new RegisterRequest("Hemang", "hemang@example.com", "short");

        assertThat(messages(violations(request)))
                .contains("Password must contain at least 8 characters");
    }

    // A password with exactly eight characters is the accepted boundary
    @Test
    void eightCharacterPasswordIsAccepted() {

        RegisterRequest request =
                new RegisterRequest("Hemang", "hemang@example.com", "12345678");

        assertThat(violations(request)).isEmpty();
    }

    // Build a valid registration request for positive tests
    private RegisterRequest validRequest() {

        return new RegisterRequest(
                "Hemang", "hemang@example.com", "password123"
        );
    }

    // Extract validation violations for a request
    private Set<ConstraintViolation<RegisterRequest>> violations(
            RegisterRequest request) {

        return validator.validate(request);
    }

    // Extract only the validation messages
    private Set<String> messages(
            Set<ConstraintViolation<RegisterRequest>> violations) {

        return violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(java.util.stream.Collectors.toSet());
    }
}
