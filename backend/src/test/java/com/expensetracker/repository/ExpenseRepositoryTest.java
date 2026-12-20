
package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class ExpenseRepositoryTest {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User user;
    private Category category;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setName("Expense Test User");
        user.setEmail("expense-repo-test@gmail.com");
        user.setPassword("encodedPassword");

        user = userRepository.save(user);

        category = new Category();
        category.setName("Food");
        category.setDescription("Food expenses");
        category.setType("EXPENSE");
        category.setUser(user);

        category = categoryRepository.save(category);
    }

    private Expense createExpense(
            String amount,
            LocalDate date) {

        Expense expense = new Expense();

        expense.setAmount(new BigDecimal(amount));
        expense.setDescription("Test expense");
        expense.setExpenseDate(date);
        expense.setCategory(category);
        expense.setUser(user);

        return expenseRepository.save(expense);
    }

    @Test
    void testSaveExpense() {

        Expense expense = createExpense(
                "500.00", LocalDate.of(2026, 12, 10));

        assertNotNull(expense.getId());
        assertEquals(new BigDecimal("500.00"), expense.getAmount());
    }

    @Test
    void testFindByUser() {

        createExpense("500.00", LocalDate.of(2026, 12, 10));

        List<Expense> expenses =
                expenseRepository.findByUser(user);

        assertEquals(1, expenses.size());
    }

    @Test
    void testFindByIdAndUser() {

        Expense expense = createExpense(
                "500.00", LocalDate.of(2026, 12, 10));

        Optional<Expense> result =
                expenseRepository.findByIdAndUser(
                        expense.getId(), user);

        assertTrue(result.isPresent());
    }

    @Test
    void testGetTotalExpenseByUserAndDate() {

        createExpense("500.00", LocalDate.of(2026, 12, 10));
        createExpense("300.00", LocalDate.of(2026, 12, 15));

        BigDecimal total =
                expenseRepository.getTotalExpenseByUserAndDate(
                        user,
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 31));

        assertEquals(0, new BigDecimal("800.00").compareTo(total));
    }

    @Test
    void testGetTotalExpenseByUserId() {

        createExpense("500.00", LocalDate.of(2026, 12, 10));
        createExpense("300.00", LocalDate.of(2026, 12, 15));

        BigDecimal total =
                expenseRepository.getTotalExpenseByUserId(
                        user.getId());

        assertEquals(0, new BigDecimal("800.00").compareTo(total));
    }

    @Test
    void testGetMonthlyExpense() {

        createExpense("500.00", LocalDate.of(2026, 12, 10));
        createExpense("300.00", LocalDate.of(2026, 12, 15));

        BigDecimal total =
                expenseRepository.getMonthlyExpense(
                        user.getId(),
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 31));

        assertEquals(0, new BigDecimal("800.00").compareTo(total));
    }

    @Test
    void testFindTop5ByUserIdOrderByExpenseDateDescIdDesc() {

        createExpense("100.00", LocalDate.of(2026, 12, 10));
        createExpense("200.00", LocalDate.of(2026, 12, 11));
        createExpense("300.00", LocalDate.of(2026, 12, 12));

        List<Expense> expenses =
                expenseRepository
                        .findTop5ByUserIdOrderByExpenseDateDescIdDesc(
                                user.getId());

        assertEquals(3, expenses.size());
        assertEquals(
                LocalDate.of(2026, 12, 12),
                expenses.get(0).getExpenseDate());
    }

    @Test
    void testFindTopSpendingCategory() {

        createExpense("500.00", LocalDate.of(2026, 12, 10));
        createExpense("300.00", LocalDate.of(2026, 12, 15));

        List<String> categories =
                expenseRepository.findTopSpendingCategory(
                        user.getId());

        assertFalse(categories.isEmpty());
        assertEquals("Food", categories.get(0));
    }

    @Test
    void testGetCategoryWiseExpense() {

        createExpense("500.00", LocalDate.of(2026, 12, 10));
        createExpense("300.00", LocalDate.of(2026, 12, 15));

        List<Object[]> results =
                expenseRepository.getCategoryWiseExpense(
                        user.getId(),
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 31));

        assertEquals(1, results.size());
        assertEquals("Food", results.get(0)[0]);
        assertEquals(
                0,
                new BigDecimal("800.00").compareTo(
                        (BigDecimal) results.get(0)[1]));
    }
}

