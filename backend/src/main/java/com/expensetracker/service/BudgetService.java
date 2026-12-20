package com.expensetracker.service;

import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.model.Budget;
import com.expensetracker.model.User;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.repository.ExpenseRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.List;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;

    public BudgetService(BudgetRepository budgetRepository,
                         UserRepository userRepository,
                         ExpenseRepository expenseRepository) {
        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
        this.expenseRepository = expenseRepository;
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private BudgetResponse convertToResponse(Budget budget) {

        BudgetResponse response = new BudgetResponse(
                budget.getId(),
                budget.getAmount(),
                budget.getMonth(),
                budget.getYear(),
                budget.getCreatedAt()
        );

        Month month = Month.valueOf(
                budget.getMonth().trim().toUpperCase()
        );

        YearMonth yearMonth = YearMonth.of(
                budget.getYear(), month
        );

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        BigDecimal totalExpense =
                expenseRepository.getTotalExpenseByUserAndDate(
                        budget.getUser(),
                        startDate,
                        endDate
                );

        BigDecimal remainingBudget =
                budget.getAmount().subtract(totalExpense);

        boolean overspending =
                totalExpense.compareTo(budget.getAmount()) > 0;

        response.setTotalExpense(totalExpense);
        response.setRemainingBudget(remainingBudget);
        response.setOverspending(overspending);

        return response;
    }

    public BudgetResponse addBudget(BudgetRequest request,
                                    Authentication authentication) {
        User user = getCurrentUser(authentication);

        Budget budget = new Budget();
        budget.setAmount(request.getAmount());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());
        budget.setUser(user);

        return convertToResponse(budgetRepository.save(budget));
    }

    public List<BudgetResponse> getAllBudgets(Authentication authentication) {
        User user = getCurrentUser(authentication);

        return budgetRepository.findByUserId(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public BudgetResponse getBudgetById(Long id,
                                        Authentication authentication) {
        User user = getCurrentUser(authentication);

        Budget budget = budgetRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        return convertToResponse(budget);
    }

    public BudgetResponse updateBudget(Long id, BudgetRequest request,
                                       Authentication authentication) {
        User user = getCurrentUser(authentication);

        Budget budget = budgetRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        budget.setAmount(request.getAmount());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());

        return convertToResponse(budgetRepository.save(budget));
    }

    @Transactional
    public void deleteBudget(Long id, Authentication authentication) {
        User user = getCurrentUser(authentication);

        Budget budget = budgetRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        budgetRepository.delete(budget);
    }
}