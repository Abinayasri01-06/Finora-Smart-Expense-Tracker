
package com.expensetracker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
})
@AutoConfigureMockMvc
@Transactional
class ReportIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;

    @BeforeEach
    void setUp() throws Exception {

        String email = "report" + UUID.randomUUID() + "@test.com";

        String registerJson = """
                {
                    "name": "Report Test User",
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

    @Test
    void getMonthlyReport_ShouldReturn200() throws Exception {

        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "12")
                        .param("year", "2026")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("DECEMBER"))
                .andExpect(jsonPath("$.year").value(2026))
                .andExpect(jsonPath("$.totalIncome").exists())
                .andExpect(jsonPath("$.totalExpense").exists())
                .andExpect(jsonPath("$.balance").exists());
    }

    @Test
    void getCategoryWiseReport_ShouldReturn200() throws Exception {

        mockMvc.perform(get("/api/reports/category-wise")
                        .param("month", "12")
                        .param("year", "2026")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getYearlyReport_ShouldReturn200() throws Exception {

        mockMvc.perform(get("/api/reports/yearly")
                        .param("year", "2026")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.year").value(2026))
                .andExpect(jsonPath("$.totalIncome").exists())
                .andExpect(jsonPath("$.totalExpense").exists())
                .andExpect(jsonPath("$.balance").exists());
    }

    @Test
    void getIncomeExpenseReport_ShouldReturn200() throws Exception {

        mockMvc.perform(get("/api/reports/income-expense")
                        .param("month", "12")
                        .param("year", "2026")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("DECEMBER"))
                .andExpect(jsonPath("$.year").value(2026))
                .andExpect(jsonPath("$.totalIncome").exists())
                .andExpect(jsonPath("$.totalExpense").exists())
                .andExpect(jsonPath("$.balance").exists());
    }

    @Test
    void getMonthlyReport_WithInvalidMonth_ShouldReturn400() throws Exception {

        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "13")
                        .param("year", "2026")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getYearlyReport_WithInvalidYear_ShouldReturn400() throws Exception {

        mockMvc.perform(get("/api/reports/yearly")
                        .param("year", "2028")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getMonthlyReport_WithoutToken_ShouldReturn401() throws Exception {

        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "12")
                        .param("year", "2026"))
                .andExpect(status().isUnauthorized());
    }
}

