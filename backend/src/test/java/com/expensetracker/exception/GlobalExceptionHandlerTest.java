package com.expensetracker.exception;

import jakarta.validation.ConstraintViolationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    // Test request class
    static class TestRequest {

        private String email;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    // Test 1: IllegalArgumentException
    @Test
    void testHandleIllegalArgument() {

        IllegalArgumentException exception =
                new IllegalArgumentException("Email already exists");

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleIllegalArgument(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Email already exists",
                response.getBody().get("message"));
    }

    // Test 2: AuthenticationException
    @Test
    void testHandleAuthentication() {

        BadCredentialsException exception =
                new BadCredentialsException("Invalid credentials");

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleAuthentication(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid email or password",
                response.getBody().get("message"));
    }

    // Test 3: Validation exception
    @Test
    void testHandleValidation() throws NoSuchMethodException {

        TestRequest target = new TestRequest();

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(target, "request");

        bindingResult.rejectValue(
                "email",
                "NotBlank",
                "Email is required"
        );

        Method method =
                TestRequest.class.getMethod("getEmail");

        MethodParameter methodParameter =
                new MethodParameter(method, -1);

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        methodParameter,
                        bindingResult
                );

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Email is required",
                response.getBody().get("email"));
    }

    // Test 4: ConstraintViolationException
    @Test
    void testHandleConstraintViolation() {

        ConstraintViolationException exception =
                new ConstraintViolationException(
                        "Month must be between 1 and 12",
                        null
                );

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleConstraintViolation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Month must be between 1 and 12",
                response.getBody().get("message"));
    }
}