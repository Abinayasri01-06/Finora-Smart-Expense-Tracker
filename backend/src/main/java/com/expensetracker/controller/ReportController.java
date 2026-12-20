
package com.expensetracker.controller;

import com.expensetracker.dto.MonthlyReportResponse;
import com.expensetracker.dto.CategoryReportResponse;
import com.expensetracker.dto.YearlyReportResponse;
import com.expensetracker.dto.IncomeExpenseReportResponse;

import com.expensetracker.service.ReportService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Validated
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly")
    public MonthlyReportResponse getMonthlyReport(
            Authentication authentication,
            @RequestParam
            @Min(value = 1, message = "Month must be between 1 and 12")
            @Max(value = 12, message = "Month must be between 1 and 12")
            int month,
            @RequestParam
            @Min(value = 1900, message = "Year must be 1900 or later")
            @Max(value = 2027, message = "Future year is not allowed")
            int year) {

        return reportService.getMonthlyReport(
                authentication, month, year);
    }

    @GetMapping("/category-wise")
    public List<CategoryReportResponse> getCategoryWiseReport(
            Authentication authentication,
            @RequestParam
            @Min(value = 1, message = "Month must be between 1 and 12")
            @Max(value = 12, message = "Month must be between 1 and 12")
            int month,
            @RequestParam
            @Min(value = 1900, message = "Year must be 1900 or later")
            @Max(value = 2027, message = "Future year is not allowed")
            int year) {

        return reportService.getCategoryWiseReport(
                authentication, month, year);
    }

    @GetMapping("/yearly")
    public YearlyReportResponse getYearlyReport(
            Authentication authentication,
            @RequestParam
            @Min(value = 1900, message = "Year must be 1900 or later")
            @Max(value = 2027, message = "Future year is not allowed")
            int year) {

        return reportService.getYearlyReport(authentication, year);
    }

    @GetMapping("/income-expense")
    public IncomeExpenseReportResponse getIncomeExpenseReport(
            Authentication authentication,
            @RequestParam
            @Min(value = 1, message = "Month must be between 1 and 12")
            @Max(value = 12, message = "Month must be between 1 and 12")
            int month,
            @RequestParam
            @Min(value = 1900, message = "Year must be 1900 or later")
            @Max(value = 2027, message = "Future year is not allowed")
            int year) {

        return reportService.getIncomeExpenseReport(
                authentication, month, year);
    }
}
