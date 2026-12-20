
package com.expensetracker.integration;

import com.expensetracker.model.User;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
})
@AutoConfigureMockMvc
@Transactional
class CategoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Register user and login
    private TestContext createTestContext() throws Exception {

        String email = "category_" + UUID.randomUUID() + "@gmail.com";
        String password = "password123";

        String registerJson = """
                {
                    "name": "Category Test User",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        String loginJson = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginResponse = objectMapper.readTree(
                loginResult.getResponse().getContentAsString()
        );

        String token = loginResponse.get("token").asText();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new TestContext(token, user);
    }

    private String categoryRequest(
            String name, String description, String type) {

        return """
                {
                    "name": "%s",
                    "description": "%s",
                    "type": "%s"
                }
                """.formatted(name, description, type);
    }

    // 1. Add Category
    @Test
    void testAddCategorySuccessfully() throws Exception {

        TestContext context = createTestContext();

        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryRequest(
                                "Food", "Food expenses", "EXPENSE")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Food"))
                .andExpect(jsonPath("$.description").value("Food expenses"))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    // 2. Get All Categories
    @Test
    void testGetAllCategoriesSuccessfully() throws Exception {

        TestContext context = createTestContext();

        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryRequest(
                                "Food", "Food expenses", "EXPENSE")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Food"))
                .andExpect(jsonPath("$[0].type").value("EXPENSE"));
    }

    // 3. Update Category
    @Test
    void testUpdateCategorySuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryRequest(
                                "Food", "Old description", "EXPENSE")))
                .andExpect(status().isCreated())
                .andReturn();

        Long categoryId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(put("/api/categories/" + categoryId)
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryRequest(
                                "Groceries", "Updated description", "EXPENSE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(categoryId))
                .andExpect(jsonPath("$.name").value("Groceries"))
                .andExpect(jsonPath("$.description").value("Updated description"));
    }

    // 4. Delete Category
    @Test
    void testDeleteCategorySuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryRequest(
                                "Temporary", "Temporary category", "EXPENSE")))
                .andExpect(status().isCreated())
                .andReturn();

        Long categoryId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(delete("/api/categories/" + categoryId)
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isNoContent());

        assertFalse(categoryRepository.findById(categoryId).isPresent());
    }

    // 5. Prevent Duplicate Category
    @Test
    void testDuplicateCategoryNotAllowed() throws Exception {

        TestContext context = createTestContext();

        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryRequest(
                                "Food", "Food expenses", "EXPENSE")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryRequest(
                                "Food", "Duplicate category", "EXPENSE")))
                .andExpect(status().isConflict());
    }

    private static class TestContext {

        private final String token;
        private final User user;

        private TestContext(String token, User user) {
            this.token = token;
            this.user = user;
        }
    }
}
