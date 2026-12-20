
package com.expensetracker.service;

import com.expensetracker.dto.RegisterRequest;
import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
})
@Transactional
class PasswordSecurityTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Test 1: Password should be stored as BCrypt hash

    @Test
    void registerUser_ShouldStoreBCryptPassword() {

        String email = "password" + UUID.randomUUID() + "@test.com";

        RegisterRequest request = new RegisterRequest();
        request.setName("Password Test");
        request.setEmail(email);
        request.setPassword("Password@123");

        userService.registerUser(request);

        User savedUser = userRepository.findByEmail(email)
                .orElseThrow();

        assertNotEquals("Password@123", savedUser.getPassword());

        assertTrue(
                passwordEncoder.matches(
                        "Password@123",
                        savedUser.getPassword()
                )
        );
    }

    // Test 2: BCrypt hash should start with $2a$, $2b$ or $2y$

    @Test
    void registerUser_ShouldGenerateBCryptHash() {

        String email = "bcrypt" + UUID.randomUUID() + "@test.com";

        RegisterRequest request = new RegisterRequest();
        request.setName("BCrypt Test");
        request.setEmail(email);
        request.setPassword("Password@123");

        userService.registerUser(request);

        User savedUser = userRepository.findByEmail(email)
                .orElseThrow();

        assertTrue(
                savedUser.getPassword().matches("^\\$2[aby]\\$.{56}$")
        );
    }

    // Test 3: Correct password should match BCrypt hash

    @Test
    void passwordEncoder_WithCorrectPassword_ShouldReturnTrue() {

        String rawPassword = "Password@123";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertTrue(
                passwordEncoder.matches(rawPassword, encodedPassword)
        );
    }

    // Test 4: Wrong password should not match BCrypt hash

    @Test
    void passwordEncoder_WithWrongPassword_ShouldReturnFalse() {

        String encodedPassword =
                passwordEncoder.encode("Password@123");

        assertFalse(
                passwordEncoder.matches(
                        "WrongPassword@123",
                        encodedPassword
                )
        );
    }

    // Test 5: BCrypt should generate different hashes for same password

    @Test
    void passwordEncoder_ShouldGenerateDifferentHashes() {

        String password = "Password@123";

        String hash1 = passwordEncoder.encode(password);
        String hash2 = passwordEncoder.encode(password);

        assertNotEquals(hash1, hash2);

        assertTrue(passwordEncoder.matches(password, hash1));
        assertTrue(passwordEncoder.matches(password, hash2));
    }
}

