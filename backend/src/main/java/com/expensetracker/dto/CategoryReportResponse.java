
package com.expensetracker.dto;

import java.math.BigDecimal;

public class CategoryReportResponse {

    private String category;
    private BigDecimal totalExpense;

    public CategoryReportResponse() {
    }

    public CategoryReportResponse(String category, BigDecimal totalExpense) {
        this.category = category;
        this.totalExpense = totalExpense;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(BigDecimal totalExpense) {
        this.totalExpense = totalExpense;
    }
}
