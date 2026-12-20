
package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class IncomeResponse {

    private Long id;
    private BigDecimal amount;
    private String source;
    private String categoryName;
    private String description;
    private LocalDate incomeDate;
    private LocalDateTime createdAt;

    public IncomeResponse() {
    }

    public IncomeResponse(
            Long id,
            BigDecimal amount,
            String source,
            String categoryName,
            String description,
            LocalDate incomeDate,
            LocalDateTime createdAt) {

        this.id = id;
        this.amount = amount;
        this.source = source;
        this.categoryName = categoryName;
        this.description = description;
        this.incomeDate = incomeDate;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getSource() {
        return source;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getIncomeDate() {
        return incomeDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
