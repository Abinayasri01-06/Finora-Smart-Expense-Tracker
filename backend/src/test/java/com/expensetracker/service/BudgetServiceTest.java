
package com.expensetracker.service;

import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.model.Budget;
import com.expensetracker.model.User;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.repository.ExpenseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private Authentication authentication;

    @Mock
    private User user;

    @InjectMocks
    private BudgetService budgetService;

    @BeforeEach
    void setUp() {

        lenient().when(authentication.getName())
                .thenReturn("test@gmail.com");

        lenient().when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        lenient().when(user.getId())
                .thenReturn(1L);

        lenient().when(expenseRepository.getTotalExpenseByUserAndDate(
                any(User.class),
                any(),
                any()
        )).thenReturn(BigDecimal.ZERO);
    }

    private Budget createBudget(Long id) {

        Budget budget = new Budget();

        budget.setId(id);
        budget.setAmount(new BigDecimal("10000.00"));
        budget.setMonth("December");
        budget.setYear(2026);
        budget.setCreatedAt(LocalDateTime.now());
        budget.setUser(user);

        return budget;
    }

    private BudgetRequest createBudgetRequest() {

        BudgetRequest request = new BudgetRequest();

        request.setAmount(new BigDecimal("15000.00"));
        request.setMonth("December");
        request.setYear(2026);

        return request;
    }

    @Test
    void testAddBudget() {

        BudgetRequest request = createBudgetRequest();

        when(budgetRepository.save(any(Budget.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BudgetResponse response =
                budgetService.addBudget(request, authentication);

        assertEquals(new BigDecimal("15000.00"), response.getAmount());
        assertEquals("December", response.getMonth());
        assertEquals(2026, response.getYear());
        assertEquals(BigDecimal.ZERO, response.getTotalExpense());
        assertEquals(new BigDecimal("15000.00"),
                response.getRemainingBudget());
        assertFalse(response.isOverspending());

        verify(budgetRepository).save(any(Budget.class));
    }

    @Test
    void testGetAllBudgets() {

        Budget budget = createBudget(1L);

        when(budgetRepository.findByUserId(1L))
                .thenReturn(List.of(budget));

        List<BudgetResponse> responses =
                budgetService.getAllBudgets(authentication);

        assertEquals(1, responses.size());
        assertEquals(new BigDecimal("10000.00"),
                responses.get(0).getAmount());
        assertEquals("December", responses.get(0).getMonth());

        verify(budgetRepository).findByUserId(1L);
    }

    @Test
    void testGetBudgetById() {

        Budget budget = createBudget(1L);

        when(budgetRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(budget));

        BudgetResponse response =
                budgetService.getBudgetById(1L, authentication);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("10000.00"), response.getAmount());
        assertEquals("December", response.getMonth());

        verify(budgetRepository).findByIdAndUserId(1L, 1L);
    }

    @Test
    void testUpdateBudget() {

        Budget budget = createBudget(1L);
        BudgetRequest request = createBudgetRequest();

        when(budgetRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(budget));

        when(budgetRepository.save(any(Budget.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BudgetResponse response =
                budgetService.updateBudget(1L, request, authentication);

        assertEquals(new BigDecimal("15000.00"), response.getAmount());
        assertEquals("December", response.getMonth());
        assertEquals(2026, response.getYear());

        verify(budgetRepository).save(budget);
    }

    @Test
    void testDeleteBudget() {

        Budget budget = createBudget(1L);

        when(budgetRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(budget));

        assertDoesNotThrow(() ->
                budgetService.deleteBudget(1L, authentication));

        verify(budgetRepository).delete(budget);
    }

    @Test
    void testBudgetNotFound() {

        when(budgetRepository.findByIdAndUserId(99L, 1L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> budgetService.getBudgetById(99L, authentication)
        );

        assertEquals("Budget not found", exception.getMessage());
    }

    @Test
    void testUpdateBudgetNotFound() {

        BudgetRequest request = createBudgetRequest();

        when(budgetRepository.findByIdAndUserId(99L, 1L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> budgetService.updateBudget(
                        99L, request, authentication)
        );

        assertEquals("Budget not found", exception.getMessage());
    }

    @Test
    void testUserNotFound() {

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> budgetService.getAllBudgets(authentication)
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void testOverspendingCalculation() {

        Budget budget = createBudget(1L);

        when(budgetRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(budget));

        when(expenseRepository.getTotalExpenseByUserAndDate(
                eq(user),
                any(),
                any()
        )).thenReturn(new BigDecimal("12000.00"));

        BudgetResponse response =
                budgetService.getBudgetById(1L, authentication);

        assertEquals(new BigDecimal("12000.00"),
                response.getTotalExpense());

        assertEquals(new BigDecimal("-2000.00"),
                response.getRemainingBudget());

        assertTrue(response.isOverspending());
    }
}

