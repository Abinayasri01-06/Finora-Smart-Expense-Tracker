package com.expensetracker.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordConfigTest {

    private PasswordConfig passwordConfig;

    @BeforeEach
    void setUp() {
        passwordConfig = new PasswordConfig();
    }

    @Test
    void testPasswordEncoderBeanCreation() {

        PasswordEncoder passwordEncoder =
                passwordConfig.passwordEncoder();

        assertNotNull(passwordEncoder);
        assertTrue(passwordEncoder instanceof BCryptPasswordEncoder);
    }

    @Test
    void testPasswordEncoding() {

        PasswordEncoder passwordEncoder =
                passwordConfig.passwordEncoder();

        String rawPassword = "password123";

        String encodedPassword =
                passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
    }

    @Test
    void testPasswordMatching() {

        PasswordEncoder passwordEncoder =
                passwordConfig.passwordEncoder();

        String rawPassword = "password123";

        String encodedPassword =
                passwordEncoder.encode(rawPassword);

        assertTrue(passwordEncoder.matches(
                rawPassword,
                encodedPassword
        ));

        assertFalse(passwordEncoder.matches(
                "wrongPassword",
                encodedPassword
        ));
    }
}