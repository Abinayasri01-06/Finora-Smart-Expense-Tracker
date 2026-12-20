package com.expensetracker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ExpenseTest {

    private Expense expense;
    private Category category;
    private User user;

    @BeforeEach
    void setUp() {
        expense = new Expense();
        category = new Category();
        user = new User();
    }

    @Test
    void testSettersAndGetters() {

        LocalDate expenseDate = LocalDate.of(2026, 12, 20);

        expense.setId(1L);
        expense.setAmount(new BigDecimal("2500.00"));
        expense.setCategory(category);
        expense.setDescription("Shopping expenses");
        expense.setExpenseDate(expenseDate);
        expense.setUser(user);

        assertEquals(1L, expense.getId());
        assertEquals(new BigDecimal("2500.00"), expense.getAmount());
        assertEquals(category, expense.getCategory());
        assertEquals("Shopping expenses", expense.getDescription());
        assertEquals(expenseDate, expense.getExpenseDate());
        assertEquals(user, expense.getUser());
    }

    @Test
    void testDefaultValues() {

        Expense newExpense = new Expense();

        assertNull(newExpense.getId());
        assertNull(newExpense.getAmount());
        assertNull(newExpense.getCategory());
        assertNull(newExpense.getDescription());
        assertNull(newExpense.getExpenseDate());
        assertNull(newExpense.getUser());
        assertNull(newExpense.getCreatedAt());
    }

    @Test
    void testOnCreateWithNullExpenseDate() {

        LocalDateTime before = LocalDateTime.now();

        expense.onCreate();

        LocalDateTime after = LocalDateTime.now();

        assertNotNull(expense.getCreatedAt());
        assertNotNull(expense.getExpenseDate());

        assertFalse(expense.getCreatedAt().isBefore(before));
        assertFalse(expense.getCreatedAt().isAfter(after));

        assertEquals(LocalDate.now(), expense.getExpenseDate());
    }

    @Test
    void testOnCreateWithExistingExpenseDate() {

        LocalDate existingDate = LocalDate.of(2026, 12, 15);

        expense.setExpenseDate(existingDate);

        expense.onCreate();

        assertEquals(existingDate, expense.getExpenseDate());
        assertNotNull(expense.getCreatedAt());
    }
}
