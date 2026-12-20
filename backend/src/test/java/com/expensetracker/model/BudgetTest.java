package com.expensetracker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BudgetTest {

    private Budget budget;
    private User user;

    @BeforeEach
    void setUp() {
        budget = new Budget();
        user = new User();
    }

    @Test
    void testSettersAndGetters() {

        LocalDateTime createdAt = LocalDateTime.now();

        budget.setId(1L);
        budget.setAmount(new BigDecimal("5000.00"));
        budget.setMonth("December");
        budget.setYear(2026);
        budget.setCreatedAt(createdAt);
        budget.setUser(user);

        assertEquals(1L, budget.getId());
        assertEquals(
                new BigDecimal("5000.00"),
                budget.getAmount()
        );
        assertEquals("December", budget.getMonth());
        assertEquals(2026, budget.getYear());
        assertEquals(createdAt, budget.getCreatedAt());
        assertEquals(user, budget.getUser());
    }

    @Test
    void testDefaultValues() {

        Budget newBudget = new Budget();

        assertNull(newBudget.getId());
        assertNull(newBudget.getAmount());
        assertNull(newBudget.getMonth());
        assertNull(newBudget.getYear());
        assertNull(newBudget.getCreatedAt());
        assertNull(newBudget.getUser());
    }

    @Test
    void testOnCreate() {

        LocalDateTime before = LocalDateTime.now();

        budget.onCreate();

        LocalDateTime after = LocalDateTime.now();

        assertNotNull(budget.getCreatedAt());

        assertFalse(budget.getCreatedAt().isBefore(before));
        assertFalse(budget.getCreatedAt().isAfter(after));
    }
}