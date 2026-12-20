
package com.expensetracker.service;

import com.expensetracker.dto.DashboardResponse;
import com.expensetracker.dto.RecentTransactionResponse;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.Income;
import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.repository.IncomeRepository;
import com.expensetracker.repository.ExpenseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private IncomeRepository incomeRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private Authentication authentication;

    @Mock
    private User user;

    @InjectMocks
    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {

        lenient().when(authentication.getName())
                .thenReturn("test@gmail.com");

        lenient().when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        lenient().when(user.getId())
                .thenReturn(1L);

        lenient().when(incomeRepository.getTotalIncomeByUserId(1L))
                .thenReturn(BigDecimal.ZERO);

        lenient().when(expenseRepository.getTotalExpenseByUserId(1L))
                .thenReturn(BigDecimal.ZERO);

        lenient().when(incomeRepository.getMonthlyIncome(
                        eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.ZERO);

        lenient().when(expenseRepository.getMonthlyExpense(
                        eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.ZERO);

        lenient().when(expenseRepository.findTopSpendingCategory(1L))
                .thenReturn(List.of());

        lenient().when(incomeRepository
                        .findTop5ByUserIdOrderByIncomeDateDescIdDesc(1L))
                .thenReturn(List.of());

        lenient().when(expenseRepository
                        .findTop5ByUserIdOrderByExpenseDateDescIdDesc(1L))
                .thenReturn(List.of());
    }

    private Income createIncome(
            String amount, String description,
            String source, LocalDate date) {

        Income income = new Income();

        income.setAmount(new BigDecimal(amount));
        income.setDescription(description);
        income.setSource(source);
        income.setIncomeDate(date);

        return income;
    }

    private Expense createExpense(
            String amount, String description,
            String categoryName, LocalDate date) {

        Category category = new Category();
        category.setName(categoryName);

        Expense expense = new Expense();

        expense.setAmount(new BigDecimal(amount));
        expense.setDescription(description);
        expense.setCategory(category);
        expense.setExpenseDate(date);

        return expense;
    }

    @Test
    void testDashboardDataRetrieval() {

        when(incomeRepository.getTotalIncomeByUserId(1L))
                .thenReturn(new BigDecimal("50000"));

        when(expenseRepository.getTotalExpenseByUserId(1L))
                .thenReturn(new BigDecimal("20000"));

        DashboardResponse response =
                dashboardService.getDashboard(authentication);

        assertNotNull(response);
        assertEquals(new BigDecimal("50000"),
                response.getTotalIncome());
        assertEquals(new BigDecimal("20000"),
                response.getTotalExpense());

        verify(userRepository).findByEmail("test@gmail.com");
    }

    @Test
    void testBalanceCalculation() {

        when(incomeRepository.getTotalIncomeByUserId(1L))
                .thenReturn(new BigDecimal("50000"));

        when(expenseRepository.getTotalExpenseByUserId(1L))
                .thenReturn(new BigDecimal("20000"));

        DashboardResponse response =
                dashboardService.getDashboard(authentication);

        assertEquals(new BigDecimal("30000"), response.getBalance());
    }

    @Test
    void testMonthlyIncomeAndExpense() {

        when(incomeRepository.getMonthlyIncome(
                eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("10000"));

        when(expenseRepository.getMonthlyExpense(
                eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("4000"));

        DashboardResponse response =
                dashboardService.getDashboard(authentication);

        assertEquals(new BigDecimal("10000"),
                response.getMonthlyIncome());

        assertEquals(new BigDecimal("4000"),
                response.getMonthlyExpense());
    }

    @Test
    void testTopSpendingCategory() {

        when(expenseRepository.findTopSpendingCategory(1L))
                .thenReturn(List.of("Food", "Shopping"));

        DashboardResponse response =
                dashboardService.getDashboard(authentication);

        assertEquals("Food", response.getTopSpendingCategory());
    }

    @Test
    void testNoExpensesYet() {

        when(expenseRepository.findTopSpendingCategory(1L))
                .thenReturn(List.of());

        DashboardResponse response =
                dashboardService.getDashboard(authentication);

        assertEquals("No expenses yet",
                response.getTopSpendingCategory());
    }

    @Test
    void testIncomeTransactionMapping() {

        Income income = createIncome(
                "5000", "Salary", "Company",
                LocalDate.of(2026, 12, 10));

        when(incomeRepository
                .findTop5ByUserIdOrderByIncomeDateDescIdDesc(1L))
                .thenReturn(List.of(income));

        DashboardResponse response =
                dashboardService.getDashboard(authentication);

        assertEquals(1, response.getRecentTransactions().size());

        RecentTransactionResponse transaction =
                response.getRecentTransactions().get(0);

        assertEquals("INCOME", transaction.getType());
        assertEquals(new BigDecimal("5000"), transaction.getAmount());
        assertEquals("Salary", transaction.getDescription());
        assertEquals("Company", transaction.getCategory());
    }

    @Test
    void testExpenseTransactionMapping() {

        Expense expense = createExpense(
                "2000", "Groceries", "Food",
                LocalDate.of(2026, 12, 12));

        when(expenseRepository
                .findTop5ByUserIdOrderByExpenseDateDescIdDesc(1L))
                .thenReturn(List.of(expense));

        DashboardResponse response =
                dashboardService.getDashboard(authentication);

        assertEquals(1, response.getRecentTransactions().size());

        RecentTransactionResponse transaction =
                response.getRecentTransactions().get(0);

        assertEquals("EXPENSE", transaction.getType());
        assertEquals(new BigDecimal("2000"), transaction.getAmount());
        assertEquals("Groceries", transaction.getDescription());
        assertEquals("Food", transaction.getCategory());
    }

    @Test
    void testRecentTransactionsSortedAndLimitedToFive() {

        List<Income> incomes = List.of(
                createIncome("1000", "Income 1", "Salary",
                        LocalDate.of(2026, 12, 10)),
                createIncome("2000", "Income 2", "Business",
                        LocalDate.of(2026, 12, 15)),
                createIncome("3000", "Income 3", "Salary",
                        LocalDate.of(2026, 12, 18))
        );

        List<Expense> expenses = List.of(
                createExpense("500", "Expense 1", "Food",
                        LocalDate.of(2026, 12, 12)),
                createExpense("600", "Expense 2", "Travel",
                        LocalDate.of(2026, 12, 17)),
                createExpense("700", "Expense 3", "Shopping",
                        LocalDate.of(2026, 12, 20))
        );

        when(incomeRepository
                .findTop5ByUserIdOrderByIncomeDateDescIdDesc(1L))
                .thenReturn(incomes);

        when(expenseRepository
                .findTop5ByUserIdOrderByExpenseDateDescIdDesc(1L))
                .thenReturn(expenses);

        DashboardResponse response =
                dashboardService.getDashboard(authentication);

        List<RecentTransactionResponse> transactions =
                response.getRecentTransactions();

        assertEquals(5, transactions.size());

        assertEquals(
                LocalDate.of(2026, 12, 20),
                transactions.get(0).getTransactionDate());

        assertEquals(
                LocalDate.of(2026, 12, 18),
                transactions.get(1).getTransactionDate());

        assertEquals(
                LocalDate.of(2026, 12, 17),
                transactions.get(2).getTransactionDate());
    }

    @Test
    void testUserNotFound() {

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> dashboardService.getDashboard(authentication)
        );

        assertEquals("User not found", exception.getMessage());
    }
}

