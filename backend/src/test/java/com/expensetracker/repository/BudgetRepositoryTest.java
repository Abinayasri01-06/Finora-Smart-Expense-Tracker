
package com.expensetracker.repository;

import com.expensetracker.model.Budget;
import com.expensetracker.model.User;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class BudgetRepositoryTest {

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private UserRepository userRepository;

    private User createUser() {

        User user = new User();

        user.setName("Test User");
        user.setEmail("budgettest@gmail.com");
        user.setPassword("encodedPassword");

        return userRepository.save(user);
    }

    private Budget createBudget(User user) {

        Budget budget = new Budget();

        budget.setAmount(new BigDecimal("5000.00"));
        budget.setMonth("December");
        budget.setYear(2026);
        budget.setUser(user);

        return budgetRepository.save(budget);
    }

    @Test
    void testSaveBudget() {

        User user = createUser();

        Budget budget = createBudget(user);

        assertNotNull(budget.getId());

        assertEquals(
                new BigDecimal("5000.00"),
                budget.getAmount()
        );

        assertEquals("December", budget.getMonth());
    }

    @Test
    void testFindByUserId() {

        User user = createUser();

        createBudget(user);

        List<Budget> budgets =
                budgetRepository.findByUserId(user.getId());

        assertEquals(1, budgets.size());
    }

    @Test
    void testFindByIdAndUserId() {

        User user = createUser();

        Budget budget = createBudget(user);

        Optional<Budget> result =
                budgetRepository.findByIdAndUserId(
                        budget.getId(),
                        user.getId()
                );

        assertTrue(result.isPresent());

        assertEquals(
                budget.getId(),
                result.get().getId()
        );
    }

    @Test
    void testFindByIdAndWrongUserId() {

        User user = createUser();

        Budget budget = createBudget(user);

        Optional<Budget> result =
                budgetRepository.findByIdAndUserId(
                        budget.getId(),
                        999L
                );

        assertTrue(result.isEmpty());
    }
}
