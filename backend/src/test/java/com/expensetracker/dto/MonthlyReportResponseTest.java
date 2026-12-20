package com.expensetracker.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MonthlyReportResponseTest {

    @Test
    void testDefaultConstructor() {

        MonthlyReportResponse response =
                new MonthlyReportResponse();

        assertNotNull(response);
        assertNull(response.getMonth());
        assertNull(response.getYear());
        assertNull(response.getTotalIncome());
        assertNull(response.getTotalExpense());
        assertNull(response.getBalance());
    }

    @Test
    void testSettersAndGetters() {

        MonthlyReportResponse response =
                new MonthlyReportResponse();

        response.setMonth("December");
        response.setYear(2026);
        response.setTotalIncome(new BigDecimal("50000.00"));
        response.setTotalExpense(new BigDecimal("20000.00"));
        response.setBalance(new BigDecimal("30000.00"));

        assertEquals("December", response.getMonth());
        assertEquals(2026, response.getYear());
        assertEquals(
                new BigDecimal("50000.00"),
                response.getTotalIncome()
        );
        assertEquals(
                new BigDecimal("20000.00"),
                response.getTotalExpense()
        );
        assertEquals(
                new BigDecimal("30000.00"),
                response.getBalance()
        );
    }
}