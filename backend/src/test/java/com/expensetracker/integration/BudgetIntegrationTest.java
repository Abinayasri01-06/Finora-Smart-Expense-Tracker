
package com.expensetracker.integration;

import com.expensetracker.model.User;
import com.expensetracker.repository.BudgetRepository;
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
class BudgetIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Register user and login to obtain JWT token
    private TestContext createTestContext() throws Exception {

        String email = "budget_" + UUID.randomUUID() + "@gmail.com";
        String password = "password123";

        String registerJson = """
                {
                    "name": "Budget Test User",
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

    private String budgetRequest(String amount, String month, int year) {

        return """
                {
                    "amount": "%s",
                    "month": "%s",
                    "year": %d
                }
                """.formatted(amount, month, year);
    }

    // 1. Add Budget
    @Test
    void testAddBudgetSuccessfully() throws Exception {

        TestContext context = createTestContext();

        mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(budgetRequest("10000.00", "DECEMBER", 2026)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.amount").value(10000.00))
                .andExpect(jsonPath("$.month").value("DECEMBER"))
                .andExpect(jsonPath("$.year").value(2026))
                .andExpect(jsonPath("$.totalExpense").exists())
                .andExpect(jsonPath("$.remainingBudget").exists())
                .andExpect(jsonPath("$.overspending").value(false));
    }

    // 2. Get All Budgets
    @Test
    void testGetAllBudgetsSuccessfully() throws Exception {

        TestContext context = createTestContext();

        mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(budgetRequest("15000.00", "DECEMBER", 2026)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/budgets")
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].amount").value(15000.00))
                .andExpect(jsonPath("$[0].month").value("DECEMBER"));
    }

    // 3. Get Budget By ID
    @Test
    void testGetBudgetByIdSuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(budgetRequest("8000.00", "DECEMBER", 2026)))
                .andExpect(status().isCreated())
                .andReturn();

        Long budgetId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(get("/api/budgets/" + budgetId)
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(budgetId))
                .andExpect(jsonPath("$.amount").value(8000.00))
                .andExpect(jsonPath("$.month").value("DECEMBER"));
    }

    // 4. Update Budget
    @Test
    void testUpdateBudgetSuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(budgetRequest("5000.00", "NOVEMBER", 2026)))
                .andExpect(status().isCreated())
                .andReturn();

        Long budgetId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(put("/api/budgets/" + budgetId)
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(budgetRequest("12000.00", "DECEMBER", 2026)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(budgetId))
                .andExpect(jsonPath("$.amount").value(12000.00))
                .andExpect(jsonPath("$.month").value("DECEMBER"))
                .andExpect(jsonPath("$.year").value(2026));
    }

    // 5. Delete Budget
    @Test
    void testDeleteBudgetSuccessfully() throws Exception {

        TestContext context = createTestContext();

        MvcResult result = mockMvc.perform(post("/api/budgets")
                        .header("Authorization", "Bearer " + context.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(budgetRequest("3000.00", "DECEMBER", 2026)))
                .andExpect(status().isCreated())
                .andReturn();

        Long budgetId = objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asLong();

        mockMvc.perform(delete("/api/budgets/" + budgetId)
                        .header("Authorization", "Bearer " + context.token))
                .andExpect(status().isNoContent());

        assertFalse(budgetRepository.findById(budgetId).isPresent());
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
