package com.expensetracker.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class IncomeExpenseReportResponseTest {

    @Test
    void testDefaultValues() {

        IncomeExpenseReportResponse response =
                new IncomeExpenseReportResponse();

        assertNotNull(response);
        assertNull(response.getMonth());
        assertEquals(0, response.getYear());
        assertNull(response.getTotalIncome());
        assertNull(response.getTotalExpense());
        assertNull(response.getBalance());
    }

    @Test
    void testSettersAndGetters() {

        IncomeExpenseReportResponse response =
                new IncomeExpenseReportResponse();

        response.setMonth("December");
        response.setYear(2026);
        response.setTotalIncome(new BigDecimal("75000.00"));
        response.setTotalExpense(new BigDecimal("25000.00"));
        response.setBalance(new BigDecimal("50000.00"));

        assertEquals("December", response.getMonth());
        assertEquals(2026, response.getYear());

        assertEquals(
                new BigDecimal("75000.00"),
                response.getTotalIncome()
        );

        assertEquals(
                new BigDecimal("25000.00"),
                response.getTotalExpense()
        );

        assertEquals(
                new BigDecimal("50000.00"),
                response.getBalance()
        );
    }
}