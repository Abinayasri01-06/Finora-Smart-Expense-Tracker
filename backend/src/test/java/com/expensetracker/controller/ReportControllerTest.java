
package com.expensetracker.controller;

import com.expensetracker.dto.MonthlyReportResponse;
import com.expensetracker.dto.CategoryReportResponse;
import com.expensetracker.dto.YearlyReportResponse;
import com.expensetracker.dto.IncomeExpenseReportResponse;

import com.expensetracker.service.ReportService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.Authentication;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ReportService reportService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ReportController reportController;

    @Test
    void testGetMonthlyReportSuccess() {

        int month = 12;
        int year = 2026;

        MonthlyReportResponse report =
                mock(MonthlyReportResponse.class);

        when(reportService.getMonthlyReport(
                authentication, month, year))
                .thenReturn(report);

        MonthlyReportResponse response =
                reportController.getMonthlyReport(
                        authentication, month, year);

        assertSame(report, response);
    }

    @Test
    void testGetMonthlyReportCallsService() {

        int month = 6;
        int year = 2026;

        MonthlyReportResponse report =
                mock(MonthlyReportResponse.class);

        when(reportService.getMonthlyReport(
                authentication, month, year))
                .thenReturn(report);

        reportController.getMonthlyReport(
                authentication, month, year);

        verify(reportService, times(1))
                .getMonthlyReport(authentication, month, year);
    }

    @Test
    void testGetCategoryWiseReportSuccess() {

        int month = 12;
        int year = 2026;

        CategoryReportResponse report =
                mock(CategoryReportResponse.class);

        when(reportService.getCategoryWiseReport(
                authentication, month, year))
                .thenReturn(List.of(report));

        List<CategoryReportResponse> response =
                reportController.getCategoryWiseReport(
                        authentication, month, year);

        assertEquals(1, response.size());
        assertSame(report, response.get(0));
    }

    @Test
    void testGetCategoryWiseReportReturnsEmptyList() {

        when(reportService.getCategoryWiseReport(
                authentication, 6, 2026))
                .thenReturn(List.of());

        List<CategoryReportResponse> response =
                reportController.getCategoryWiseReport(
                        authentication, 6, 2026);

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void testGetYearlyReportSuccess() {

        int year = 2026;

        YearlyReportResponse report =
                mock(YearlyReportResponse.class);

        when(reportService.getYearlyReport(authentication, year))
                .thenReturn(report);

        YearlyReportResponse response =
                reportController.getYearlyReport(
                        authentication, year);

        assertSame(report, response);
    }

    @Test
    void testGetYearlyReportCallsService() {

        int year = 2025;

        YearlyReportResponse report =
                mock(YearlyReportResponse.class);

        when(reportService.getYearlyReport(authentication, year))
                .thenReturn(report);

        reportController.getYearlyReport(authentication, year);

        verify(reportService, times(1))
                .getYearlyReport(authentication, year);
    }

    @Test
    void testGetIncomeExpenseReportSuccess() {

        int month = 12;
        int year = 2026;

        IncomeExpenseReportResponse report =
                mock(IncomeExpenseReportResponse.class);

        when(reportService.getIncomeExpenseReport(
                authentication, month, year))
                .thenReturn(report);

        IncomeExpenseReportResponse response =
                reportController.getIncomeExpenseReport(
                        authentication, month, year);

        assertSame(report, response);
    }

    @Test
    void testGetIncomeExpenseReportCallsService() {

        int month = 6;
        int year = 2026;

        IncomeExpenseReportResponse report =
                mock(IncomeExpenseReportResponse.class);

        when(reportService.getIncomeExpenseReport(
                authentication, month, year))
                .thenReturn(report);

        reportController.getIncomeExpenseReport(
                authentication, month, year);

        verify(reportService, times(1))
                .getIncomeExpenseReport(
                        authentication, month, year);
    }
}
