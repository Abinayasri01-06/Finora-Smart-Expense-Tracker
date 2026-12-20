
package com.expensetracker.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    private final String secretKey =
            "ThisIsASecretKeyForJwtTesting12345678901234567890";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();

        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                secretKey
        );
    }

    // Test 1: Generate JWT token
    @Test
    void testGenerateToken() {

        String token =
                jwtService.generateToken("test@gmail.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    // Test 2: Extract email from token
    @Test
    void testExtractEmail() {

        String token =
                jwtService.generateToken("test@gmail.com");

        String email = jwtService.extractEmail(token);

        assertEquals("test@gmail.com", email);
    }

    // Test 3: Validate correct token
    @Test
    void testIsTokenValid() {

        String token =
                jwtService.generateToken("test@gmail.com");

        boolean result =
                jwtService.isTokenValid(
                        token,
                        "test@gmail.com"
                );

        assertTrue(result);
    }

    // Test 4: Validate token with wrong email
    @Test
    void testIsTokenValidWithWrongEmail() {

        String token =
                jwtService.generateToken("test@gmail.com");

        boolean result =
                jwtService.isTokenValid(
                        token,
                        "wrong@gmail.com"
                );

        assertFalse(result);
    }

    // Test 5: Invalid token
    @Test
    void testExtractEmailWithInvalidToken() {

        assertThrows(
                Exception.class,
                () -> jwtService.extractEmail("invalid-token")
        );
    }
}

