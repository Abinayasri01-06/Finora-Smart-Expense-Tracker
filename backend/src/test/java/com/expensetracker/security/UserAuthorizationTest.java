
package com.expensetracker.security;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.service.ExpenseService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
})
@Transactional
class UserAuthorizationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ExpenseService expenseService;

    private User userA;
    private User userB;

    private Expense expenseA;
    private Expense expenseB;

    private Authentication authenticationA;
    private Authentication authenticationB;

    @BeforeEach
    void setUp() {

        userA = createUser("User A", "usera@test.com");
        userB = createUser("User B", "userb@test.com");

        authenticationA = new UsernamePasswordAuthenticationToken(
                userA.getEmail(), null
        );

        authenticationB = new UsernamePasswordAuthenticationToken(
                userB.getEmail(), null
        );

        Category categoryA = createCategory("Food A", userA);
        Category categoryB = createCategory("Food B", userB);

        expenseA = createExpense(userA, categoryA, "100");
        expenseB = createExpense(userB, categoryB, "200");
    }

    private User createUser(String name, String email) {

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword("testPassword");

        return userRepository.save(user);
    }

    private Category createCategory(String name, User user) {

        Category category = new Category();
        category.setName(name);
        category.setDescription("Test category");
        category.setType("EXPENSE");
        category.setUser(user);

        return categoryRepository.save(category);
    }

    private Expense createExpense(
            User user,
            Category category,
            String amount) {

        Expense expense = new Expense();
        expense.setAmount(new BigDecimal(amount));
        expense.setCategory(category);
        expense.setDescription("Test expense");
        expense.setExpenseDate(LocalDate.now());
        expense.setUser(user);

        return expenseRepository.save(expense);
    }

    @Test
    void userShouldOnlySeeOwnExpenses() {

        var expenses = expenseService.getAllExpenses(authenticationA);

        assertEquals(1, expenses.size());
        assertEquals(expenseA.getId(), expenses.get(0).getId());
    }

    @Test
    void userShouldNotAccessAnotherUsersExpense() {

        assertThrows(
                IllegalArgumentException.class,
                () -> expenseService.getExpenseById(
                        expenseB.getId(),
                        authenticationA
                )
        );
    }

    @Test
    void userShouldNotDeleteAnotherUsersExpense() {

        assertThrows(
                IllegalArgumentException.class,
                () -> expenseService.deleteExpense(
                        expenseB.getId(),
                        authenticationA
                )
        );

        assertTrue(expenseRepository.existsById(expenseB.getId()));
    }

    @Test
    void userShouldAccessOwnExpense() {

        var response = expenseService.getExpenseById(
                expenseA.getId(),
                authenticationA
        );

        assertEquals(expenseA.getId(), response.getId());
    }
}
