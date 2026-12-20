
package com.expensetracker.service;

import com.expensetracker.dto.MonthlyReportResponse;
import com.expensetracker.dto.CategoryReportResponse;
import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.repository.IncomeRepository;
import com.expensetracker.repository.ExpenseRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import com.expensetracker.dto.YearlyReportResponse;

import com.expensetracker.dto.IncomeExpenseReportResponse;

@Service
public class ReportService {

    private final UserRepository userRepository;
    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;

    public ReportService(
            UserRepository userRepository,
            IncomeRepository incomeRepository,
            ExpenseRepository expenseRepository) {

        this.userRepository = userRepository;
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
    }

    public MonthlyReportResponse getMonthlyReport(
            Authentication authentication,
            int month,
            int year) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long userId = user.getId();

        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        BigDecimal totalIncome =
                incomeRepository.getMonthlyIncome(
                        userId, startDate, endDate);

        BigDecimal totalExpense =
                expenseRepository.getMonthlyExpense(
                        userId, startDate, endDate);

        MonthlyReportResponse response = new MonthlyReportResponse();

        response.setMonth(yearMonth.getMonth().name());
        response.setYear(year);
        response.setTotalIncome(totalIncome);
        response.setTotalExpense(totalExpense);
        response.setBalance(totalIncome.subtract(totalExpense));

        return response;
    }

    public List<CategoryReportResponse> getCategoryWiseReport(
            Authentication authentication,
            int month,
            int year) {

        System.out.println("CATEGORY REPORT METHOD CALLED");

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Object[]> results =
                expenseRepository.getCategoryWiseExpense(
                        user.getId(), startDate, endDate);

        List<CategoryReportResponse> response = new ArrayList<>();

        for (Object[] result : results) {

            response.add(new CategoryReportResponse(
                    (String) result[0],
                    (BigDecimal) result[1]
            ));
        }

        return response;
    }
    public YearlyReportResponse getYearlyReport(
            Authentication authentication,
            int year) {
        System.out.println("YEARLY REPORT METHOD CALLED");

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);

        BigDecimal totalIncome =
                incomeRepository.getMonthlyIncome(
                        user.getId(), startDate, endDate);

        BigDecimal totalExpense =
                expenseRepository.getMonthlyExpense(
                        user.getId(), startDate, endDate);

        YearlyReportResponse response = new YearlyReportResponse();

        response.setYear(year);
        response.setTotalIncome(totalIncome);
        response.setTotalExpense(totalExpense);
        response.setBalance(totalIncome.subtract(totalExpense));

        return response;
    }

    public IncomeExpenseReportResponse getIncomeExpenseReport(
            Authentication authentication,
            int month,
            int year) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        BigDecimal totalIncome =
                incomeRepository.getMonthlyIncome(
                        user.getId(), startDate, endDate);

        BigDecimal totalExpense =
                expenseRepository.getMonthlyExpense(
                        user.getId(), startDate, endDate);

        IncomeExpenseReportResponse response =
                new IncomeExpenseReportResponse();

        response.setMonth(yearMonth.getMonth().name());
        response.setYear(year);
        response.setTotalIncome(totalIncome);
        response.setTotalExpense(totalExpense);
        response.setBalance(totalIncome.subtract(totalExpense));

        return response;
    }

}
