package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BudgetResponse {

    private Long id;
    private BigDecimal amount;
    private String month;
    private Integer year;
    private LocalDateTime createdAt;

    private BigDecimal totalExpense;
    private BigDecimal remainingBudget;
    private boolean overspending;

    public BudgetResponse() {
    }

    public BudgetResponse(Long id, BigDecimal amount, String month,
                          Integer year, LocalDateTime createdAt) {
        this.id = id;
        this.amount = amount;
        this.month = month;
        this.year = year;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(BigDecimal totalExpense) {
        this.totalExpense = totalExpense;
    }

    public BigDecimal getRemainingBudget() {
        return remainingBudget;
    }

    public void setRemainingBudget(BigDecimal remainingBudget) {
        this.remainingBudget = remainingBudget;
    }

    public boolean isOverspending() {
        return overspending;
    }

    public void setOverspending(boolean overspending) {
        this.overspending = overspending;
    }
}