
package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RecentTransactionResponse {

    private String type;
    private BigDecimal amount;
    private String description;
    private String category;
    private LocalDate transactionDate;

    public RecentTransactionResponse() {
    }

    public RecentTransactionResponse(
            String type,
            BigDecimal amount,
            String description,
            String category,
            LocalDate transactionDate) {
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.category = category;
        this.transactionDate = transactionDate;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }
}
