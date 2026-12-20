package com.expensetracker.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CategoryReportResponseTest {

    @Test
    void testDefaultConstructor() {

        CategoryReportResponse response =
                new CategoryReportResponse();

        assertNotNull(response);
        assertNull(response.getCategory());
        assertNull(response.getTotalExpense());
    }

    @Test
    void testParameterizedConstructor() {

        CategoryReportResponse response =
                new CategoryReportResponse(
                        "Food",
                        new BigDecimal("5000.00")
                );

        assertEquals("Food", response.getCategory());

        assertEquals(
                new BigDecimal("5000.00"),
                response.getTotalExpense()
        );
    }

    @Test
    void testSettersAndGetters() {

        CategoryReportResponse response =
                new CategoryReportResponse();

        response.setCategory("Travel");
        response.setTotalExpense(new BigDecimal("3000.00"));

        assertEquals("Travel", response.getCategory());

        assertEquals(
                new BigDecimal("3000.00"),
                response.getTotalExpense()
        );
    }
}