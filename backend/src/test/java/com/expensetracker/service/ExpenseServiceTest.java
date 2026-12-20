package com.expensetracker.service;

import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private Authentication authentication;

    @Mock
    private User user;

    @Mock
    private Category category;

    @InjectMocks
    private ExpenseService expenseService;

    private ExpenseRequest request;

    @BeforeEach
    void setUp() {

        request = new ExpenseRequest();

        request.setAmount(new BigDecimal("1500.00"));
        request.setCategoryId(10L);
        request.setDescription("Shopping");
        request.setExpenseDate(LocalDate.of(2026, 12, 10));
    }

    private void mockCurrentUserAndCategory() {

        lenient().when(authentication.getName())
                .thenReturn("test@gmail.com");

        lenient().when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        lenient().when(categoryRepository.findByIdAndUser(10L, user))
                .thenReturn(Optional.of(category));

        lenient().when(category.getName())
                .thenReturn("Shopping");
    }

    private Expense createExpense(Long id) {

        Expense expense = new Expense();

        expense.setId(id);
        expense.setAmount(new BigDecimal("1500.00"));
        expense.setCategory(category);
        expense.setDescription("Shopping");
        expense.setExpenseDate(LocalDate.of(2026, 12, 10));
        expense.setUser(user);

        return expense;
    }

    @Test
    void testAddExpense() {

        mockCurrentUserAndCategory();

        Expense savedExpense = createExpense(1L);

        when(expenseRepository.save(any(Expense.class)))
                .thenReturn(savedExpense);

        ExpenseResponse response =
                expenseService.addExpense(request, authentication);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("1500.00"), response.getAmount());
        assertEquals("Shopping", response.getCategory());

        verify(expenseRepository, times(1))
                .save(any(Expense.class));
    }

    @Test
    void testGetAllExpenses() {

        mockCurrentUserAndCategory();

        Expense expense = createExpense(1L);

        when(expenseRepository.findByUser(user))
                .thenReturn(List.of(expense));

        List<ExpenseResponse> response =
                expenseService.getAllExpenses(authentication);

        assertEquals(1, response.size());
        assertEquals("Shopping", response.get(0).getCategory());
    }

    @Test
    void testGetExpenseById() {

        mockCurrentUserAndCategory();

        Expense expense = createExpense(1L);

        when(expenseRepository.findByIdAndUser(1L, user))
                .thenReturn(Optional.of(expense));

        ExpenseResponse response =
                expenseService.getExpenseById(1L, authentication);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("1500.00"), response.getAmount());
    }

    @Test
    void testUpdateExpense() {

        mockCurrentUserAndCategory();

        Expense expense = createExpense(1L);

        when(expenseRepository.findByIdAndUser(1L, user))
                .thenReturn(Optional.of(expense));

        when(expenseRepository.save(any(Expense.class)))
                .thenReturn(expense);

        request.setAmount(new BigDecimal("2000.00"));
        request.setDescription("Updated shopping");

        ExpenseResponse response =
                expenseService.updateExpense(1L, request, authentication);

        assertEquals(new BigDecimal("2000.00"), response.getAmount());
        assertEquals("Updated shopping", response.getDescription());
    }

    @Test
    void testDeleteExpense() {

        mockCurrentUserAndCategory();

        Expense expense = createExpense(1L);

        when(expenseRepository.findByIdAndUser(1L, user))
                .thenReturn(Optional.of(expense));

        expenseService.deleteExpense(1L, authentication);

        verify(expenseRepository, times(1))
                .delete(expense);
    }

    @Test
    void testExpenseNotFound() {

        when(authentication.getName())
                .thenReturn("test@gmail.com");

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(expenseRepository.findByIdAndUser(99L, user))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> expenseService.getExpenseById(99L, authentication)
        );
    }

    @Test
    void testCategoryNotFound() {

        when(authentication.getName())
                .thenReturn("test@gmail.com");

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(categoryRepository.findByIdAndUser(10L, user))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> expenseService.addExpense(request, authentication)
        );
    }

    @Test
    void testUserNotFound() {

        when(authentication.getName())
                .thenReturn("test@gmail.com");

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> expenseService.getAllExpenses(authentication)
        );
    }
}

