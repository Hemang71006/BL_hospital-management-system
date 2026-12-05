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
 * Module       : Authentication - Login DTO
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Verifies the bean-validation rules declared on LoginRequest,
 * including required credentials and email format.
 */

class LoginRequestTest {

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

    // A complete login request must pass validation
    @Test
    void validRequestHasNoViolations() {

        assertThat(violations(validRequest())).isEmpty();
    }

    // A null email must be rejected
    @Test
    void nullEmailIsRejected() {

        LoginRequest request = new LoginRequest(null, "password123");

        assertThat(messages(violations(request))).contains("Email is required");
    }

    // A blank email must be rejected
    @Test
    void blankEmailIsRejected() {

        LoginRequest request = new LoginRequest("   ", "password123");

        assertThat(messages(violations(request))).contains("Email is required");
    }

    // A malformed email must be rejected
    @Test
    void invalidEmailIsRejected() {

        LoginRequest request = new LoginRequest("not-an-email", "password123");

        assertThat(messages(violations(request)))
                .contains("Enter a valid email address");
    }

    // A null password must be rejected
    @Test
    void nullPasswordIsRejected() {

        LoginRequest request = new LoginRequest("hemang@example.com", null);

        assertThat(messages(violations(request))).contains("Password is required");
    }

    // A blank password must be rejected
    @Test
    void blankPasswordIsRejected() {

        LoginRequest request = new LoginRequest("hemang@example.com", "   ");

        assertThat(messages(violations(request))).contains("Password is required");
    }

    // Build a valid login request for positive tests
    private LoginRequest validRequest() {

        return new LoginRequest("hemang@example.com", "password123");
    }

    // Extract validation violations for a request
    private Set<ConstraintViolation<LoginRequest>> violations(
            LoginRequest request) {

        return validator.validate(request);
    }

    // Extract only the validation messages
    private Set<String> messages(
            Set<ConstraintViolation<LoginRequest>> violations) {

        return violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(java.util.stream.Collectors.toSet());
    }
}
