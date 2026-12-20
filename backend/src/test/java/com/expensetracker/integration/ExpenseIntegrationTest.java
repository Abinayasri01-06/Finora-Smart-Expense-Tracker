
package com.expensetracker.integration;

import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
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
class ExpenseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Create user, login, generate JWT and create expense category
    private TestContext createTestContext() throws Exception {

        String email = "expense_" + UUID.randomUUID() + "@gmail.com";
        String password = "password123";

        // Register user
        String registerBody = """
                {
                    "name": "Expense Test User",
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

        // Create EXPENSE category
        Category category = new Category();
        category.setName("Food");
        category.setDescription("Food expenses");
        category.setType("EXPENSE");
        category.setUser(user);

        Category savedCategory = categoryRepository.save(category);

        return new TestContext(token, savedCategory.getId());
    }

    // Prepare expense request JSON
    private String expenseRequest(Long categoryId,
                                  String amount,
                                  String description) {

        return """
                {
                    "amount": "%s",
                    "categoryId": %d,
                    "description": "%s",
                    "expenseDate": "2026-12-20"
                }
                """.formatted(amount, categoryId, description);
    }

    // Test 1: Add Expense
    @Test
    void testAddExpenseSuccessfully() throws Exception {

        TestContext context = createTestContext();

        mockMvc.perform(post("/api/expenses")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseRequest(
                                context.categoryId,
                                "500.00",
                                "Lunch expense"
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.amount").value(500.00))
                .andExpect(jsonPath("$.category").value("Food"))
                .andExpect(jsonPath("$.description").value("Lunch expense"));
    }

    // Test 2: Get All Expenses
    @Test
    void testGetAllExpensesSuccessfully() throws Exception {

        TestContext context = createTestContext();

        mockMvc.perform(post("/api/expenses")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseRequest(
                                context.categoryId,
                                "750.00",
                                "Travel expense"
                        )))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/expenses")
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$",
                        org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].description")
                        .value("Travel expense"));
    }

    // Test 3: Get Expense By ID
    @Test
    void testGetExpenseByIdSuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(
                        post("/api/expenses")
                                .header("Authorization", "Bearer " + context.token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(expenseRequest(
                                        context.categoryId,
                                        "1200.00",
                                        "Shopping expense"
                                )))
                .andExpect(status().isCreated())
                .andReturn();

        Long expenseId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(get("/api/expenses/" + expenseId)
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expenseId))
                .andExpect(jsonPath("$.amount").value(1200.00))
                .andExpect(jsonPath("$.description")
                        .value("Shopping expense"));
    }

    // Test 4: Update Expense
    @Test
    void testUpdateExpenseSuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(
                        post("/api/expenses")
                                .header("Authorization", "Bearer " + context.token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(expenseRequest(
                                        context.categoryId,
                                        "300.00",
                                        "Old expense"
                                )))
                .andExpect(status().isCreated())
                .andReturn();

        Long expenseId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(put("/api/expenses/" + expenseId)
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseRequest(
                                context.categoryId,
                                "900.00",
                                "Updated expense"
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expenseId))
                .andExpect(jsonPath("$.amount").value(900.00))
                .andExpect(jsonPath("$.description")
                        .value("Updated expense"));
    }

    // Test 5: Delete Expense
    @Test
    void testDeleteExpenseSuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(
                        post("/api/expenses")
                                .header("Authorization", "Bearer " + context.token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(expenseRequest(
                                        context.categoryId,
                                        "200.00",
                                        "Temporary expense"
                                )))
                .andExpect(status().isCreated())
                .andReturn();

        Long expenseId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(delete("/api/expenses/" + expenseId)
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isNoContent());

        assertFalse(expenseRepository.findById(expenseId).isPresent());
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
