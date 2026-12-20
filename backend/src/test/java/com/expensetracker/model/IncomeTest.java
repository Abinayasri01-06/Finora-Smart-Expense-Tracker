package com.expensetracker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class IncomeTest {

    private Income income;
    private Category category;
    private User user;

    @BeforeEach
    void setUp() {
        income = new Income();
        category = new Category();
        user = new User();
    }

    @Test
    void testSettersAndGetters() {

        LocalDate incomeDate = LocalDate.of(2026, 12, 20);

        income.setId(1L);
        income.setAmount(new BigDecimal("50000.00"));
        income.setSource("Salary");
        income.setDescription("Monthly salary");
        income.setIncomeDate(incomeDate);
        income.setCategory(category);
        income.setUser(user);

        assertEquals(1L, income.getId());
        assertEquals(new BigDecimal("50000.00"), income.getAmount());
        assertEquals("Salary", income.getSource());
        assertEquals("Monthly salary", income.getDescription());
        assertEquals(incomeDate, income.getIncomeDate());
        assertEquals(category, income.getCategory());
        assertEquals(user, income.getUser());
    }

    @Test
    void testDefaultValues() {

        Income newIncome = new Income();

        assertNull(newIncome.getId());
        assertNull(newIncome.getAmount());
        assertNull(newIncome.getSource());
        assertNull(newIncome.getDescription());
        assertNull(newIncome.getIncomeDate());
        assertNull(newIncome.getCategory());
        assertNull(newIncome.getUser());
        assertNull(newIncome.getCreatedAt());
    }

    @Test
    void testOnCreateWithNullIncomeDate() {

        LocalDateTime before = LocalDateTime.now();

        income.onCreate();

        LocalDateTime after = LocalDateTime.now();

        assertNotNull(income.getCreatedAt());
        assertNotNull(income.getIncomeDate());

        assertFalse(income.getCreatedAt().isBefore(before));
        assertFalse(income.getCreatedAt().isAfter(after));

        assertEquals(LocalDate.now(), income.getIncomeDate());
    }

    @Test
    void testOnCreateWithExistingIncomeDate() {

        LocalDate existingDate = LocalDate.of(2026, 12, 15);

        income.setIncomeDate(existingDate);

        income.onCreate();

        assertEquals(existingDate, income.getIncomeDate());
        assertNotNull(income.getCreatedAt());
    }
}