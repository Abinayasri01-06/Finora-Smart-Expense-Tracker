package com.expensetracker.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class YearlyReportResponseTest {

    @Test
    void testDefaultValues() {

        YearlyReportResponse response =
                new YearlyReportResponse();

        assertNotNull(response);
        assertEquals(0, response.getYear());
        assertNull(response.getTotalIncome());
        assertNull(response.getTotalExpense());
        assertNull(response.getBalance());
    }

    @Test
    void testSettersAndGetters() {

        YearlyReportResponse response =
                new YearlyReportResponse();

        response.setYear(2026);
        response.setTotalIncome(new BigDecimal("100000.00"));
        response.setTotalExpense(new BigDecimal("40000.00"));
        response.setBalance(new BigDecimal("60000.00"));

        assertEquals(2026, response.getYear());

        assertEquals(
                new BigDecimal("100000.00"),
                response.getTotalIncome()
        );

        assertEquals(
                new BigDecimal("40000.00"),
                response.getTotalExpense()
        );

        assertEquals(
                new BigDecimal("60000.00"),
                response.getBalance()
        );
    }
}
