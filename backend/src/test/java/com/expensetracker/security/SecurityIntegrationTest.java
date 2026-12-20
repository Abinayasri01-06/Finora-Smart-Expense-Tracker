
package com.expensetracker.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
})
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;

    @BeforeEach
    void setUp() throws Exception {

        String email = "security" + UUID.randomUUID() + "@test.com";

        String registerJson = """
                {
                    "name": "Security Test User",
                    "email": "%s",
                    "password": "Password@123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        String loginJson = """
                {
                    "email": "%s",
                    "password": "Password@123"
                }
                """.formatted(email);

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonNode = objectMapper.readTree(response);
        token = jsonNode.get("token").asText();
    }

    // Test 1: Valid JWT token

    @Test
    void accessDashboard_WithValidToken_ShouldReturn200()
            throws Exception {

        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    // Test 2: Missing JWT token

    @Test
    void accessDashboard_WithoutToken_ShouldReturn401()
            throws Exception {

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    // Test 3: Invalid JWT token

    @Test
    void accessDashboard_WithInvalidToken_ShouldReturn401()
            throws Exception {

        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized());
    }

    // Test 4: Empty Bearer token

    @Test
    void accessDashboard_WithEmptyToken_ShouldReturn401()
            throws Exception {

        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer "))
                .andExpect(status().isUnauthorized());
    }
}
