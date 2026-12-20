
package com.expensetracker.integration;

import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
})
@AutoConfigureMockMvc
@Transactional
class UserRegistrationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    // Test 1: Successful User Registration
    @Test
    void testUserRegistrationSuccessfully() throws Exception {

        String email = "integration_" + UUID.randomUUID() + "@gmail.com";

        String requestBody = """
                {
                    "name": "Integration User",
                    "email": "%s",
                    "password": "password123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().string(
                        "User registered successfully!"
                ));

        User savedUser = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new AssertionError("User was not saved"));

        assertEquals("Integration User", savedUser.getName());
        assertEquals(email, savedUser.getEmail());
        assertNotEquals("password123", savedUser.getPassword());
    }

    // Test 2: Successful User Login
    @Test
    void testUserLoginSuccessfully() throws Exception {

        String email = "login_" + UUID.randomUUID() + "@gmail.com";
        String password = "password123";

        String registerBody = """
                {
                    "name": "Login User",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated());

        String loginBody = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    // Test 3: Login with Invalid Password
    @Test
    void testUserLoginWithInvalidPassword() throws Exception {

        String email = "invalid_" + UUID.randomUUID() + "@gmail.com";

        String registerBody = """
                {
                    "name": "Invalid Login User",
                    "email": "%s",
                    "password": "password123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated());

        String loginBody = """
                {
                    "email": "%s",
                    "password": "wrongpassword"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isUnauthorized());
    }
}
