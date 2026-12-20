
package com.expensetracker.integration;

import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.IncomeRepository;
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
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
@SpringBootTest(properties = {
        "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
})
@AutoConfigureMockMvc
@Transactional
class IncomeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private IncomeRepository incomeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Create user, login, generate JWT and create income category
    private TestContext createTestContext() throws Exception {

        String email = "income_" + UUID.randomUUID() + "@gmail.com";
        String password = "password123";

        // Register user
        String registerBody = """
                {
                    "name": "Income Test User",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated());

        // Login user
        String loginBody = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginResponse = objectMapper.readTree(
                loginResult.getResponse().getContentAsString()
        );

        String token = loginResponse.get("token").asText();

        // Get registered user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new AssertionError("User not found"));

        // Create INCOME category
        Category category = new Category();
        category.setName("Salary");
        category.setDescription("Monthly salary");
        category.setType("INCOME");
        category.setUser(user);

        Category savedCategory = categoryRepository.save(category);

        return new TestContext(token, savedCategory.getId());
    }

    // Prepare income request JSON
    private String incomeRequest(Long categoryId, String source,
                                 String amount) {

        return """
                {
                    "amount": "%s",
                    "source": "%s",
                    "categoryId": %d,
                    "description": "Integration test income",
                    "incomeDate": "2026-12-20"
                }
                """.formatted(amount, source, categoryId);
    }

    // Test 1: Add Income
    @Test
    void testAddIncomeSuccessfully() throws Exception {

        TestContext context = createTestContext();

        mockMvc.perform(post("/api/incomes")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(incomeRequest(
                                context.categoryId,
                                "Monthly Salary",
                                "50000.00"
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.amount").value(50000.00))
                .andExpect(jsonPath("$.source").value("Monthly Salary"))
                .andExpect(jsonPath("$.categoryName").value("Salary"));
    }

    // Test 2: Get All Incomes
    @Test
    void testGetAllIncomesSuccessfully() throws Exception {

        TestContext context = createTestContext();

        mockMvc.perform(post("/api/incomes")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(incomeRequest(
                                context.categoryId,
                                "Freelance",
                                "15000.00"
                        )))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/incomes")
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].source").value("Freelance"));
    }

    // Test 3: Get Income By ID
    @Test
    void testGetIncomeByIdSuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(
                        post("/api/incomes")
                                .header("Authorization", "Bearer " + context.token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(incomeRequest(
                                        context.categoryId,
                                        "Business Income",
                                        "25000.00"
                                )))
                .andExpect(status().isCreated())
                .andReturn();

        Long incomeId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(get("/api/incomes/" + incomeId)
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(incomeId))
                .andExpect(jsonPath("$.source").value("Business Income"))
                .andExpect(jsonPath("$.amount").value(25000.00));
    }

    // Test 4: Update Income
    @Test
    void testUpdateIncomeSuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(
                        post("/api/incomes")
                                .header("Authorization", "Bearer " + context.token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(incomeRequest(
                                        context.categoryId,
                                        "Old Salary",
                                        "30000.00"
                                )))
                .andExpect(status().isCreated())
                .andReturn();

        Long incomeId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(put("/api/incomes/" + incomeId)
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(incomeRequest(
                                context.categoryId,
                                "Updated Salary",
                                "45000.00"
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(incomeId))
                .andExpect(jsonPath("$.source").value("Updated Salary"))
                .andExpect(jsonPath("$.amount").value(45000.00));
    }

    // Test 5: Delete Income
    @Test
    void testDeleteIncomeSuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(
                        post("/api/incomes")
                                .header("Authorization", "Bearer " + context.token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(incomeRequest(
                                        context.categoryId,
                                        "Temporary Income",
                                        "10000.00"
                                )))
                .andExpect(status().isCreated())
                .andReturn();

        Long incomeId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(delete("/api/incomes/" + incomeId)
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isNoContent());

        assertFalse(incomeRepository.findById(incomeId).isPresent());
    }

    // Helper class
    private static class TestContext {

        private final String token;
        private final Long categoryId;

        private TestContext(String token, Long categoryId) {
            this.token = token;
            this.categoryId = categoryId;
        }
    }
}

