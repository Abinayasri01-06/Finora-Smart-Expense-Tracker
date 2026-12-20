
package com.expensetracker.service;

import com.expensetracker.dto.DashboardResponse;
import com.expensetracker.dto.RecentTransactionResponse;
import com.expensetracker.model.User;
import com.expensetracker.model.Income;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.repository.IncomeRepository;
import com.expensetracker.repository.ExpenseRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;

    public DashboardService(
            UserRepository userRepository,
            IncomeRepository incomeRepository,
            ExpenseRepository expenseRepository) {
        this.userRepository = userRepository;
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
    }

    public DashboardResponse getDashboard(Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long userId = user.getId();

        BigDecimal totalIncome =
                incomeRepository.getTotalIncomeByUserId(userId);

        BigDecimal totalExpense =
                expenseRepository.getTotalExpenseByUserId(userId);

        BigDecimal balance = totalIncome.subtract(totalExpense);

        YearMonth currentMonth = YearMonth.now();
        LocalDate startDate = currentMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();

        BigDecimal monthlyIncome =
                incomeRepository.getMonthlyIncome(userId, startDate, endDate);

        BigDecimal monthlyExpense =
                expenseRepository.getMonthlyExpense(userId, startDate, endDate);

        // Top spending category
        List<String> topCategories =
                expenseRepository.findTopSpendingCategory(userId);

        String topSpendingCategory = topCategories.isEmpty()
                ? "No expenses yet"
                : topCategories.get(0);

        // Recent transactions
        List<RecentTransactionResponse> transactions = new ArrayList<>();

        List<Income> incomes =
                incomeRepository.findTop5ByUserIdOrderByIncomeDateDescIdDesc(userId);

        for (Income income : incomes) {
            transactions.add(new RecentTransactionResponse(
                    "INCOME",
                    income.getAmount(),
                    income.getDescription(),
                    income.getSource(),
                    income.getIncomeDate()
            ));
        }

        List<Expense> expenses =
                expenseRepository.findTop5ByUserIdOrderByExpenseDateDescIdDesc(userId);

        for (Expense expense : expenses) {
            transactions.add(new RecentTransactionResponse(
                    "EXPENSE",
                    expense.getAmount(),
                    expense.getDescription(),
                    expense.getCategory().getName(),
                    expense.getExpenseDate()
            ));
        }

        transactions.sort(
                Comparator.comparing(
                        RecentTransactionResponse::getTransactionDate
                ).reversed()
        );

        List<RecentTransactionResponse> recentTransactions =
                transactions.stream().limit(5).toList();

        // Dashboard response
        DashboardResponse response = new DashboardResponse();

        response.setTotalIncome(totalIncome);
        response.setTotalExpense(totalExpense);
        response.setBalance(balance);
        response.setMonthlyIncome(monthlyIncome);
        response.setMonthlyExpense(monthlyExpense);
        response.setTopSpendingCategory(topSpendingCategory);
        response.setRecentTransactions(recentTransactions);

        return response;
    }
}
