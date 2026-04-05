package com.financedashboard.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payload for updating an existing financial record.
 * All fields are optional - only non-null values are applied.
 */
public class UpdateRecordRequest {

    @Positive(message = "Amount must be greater than zero")
    private BigDecimal amount;

    private String type;

    @Size(max = 50, message = "Category must not exceed 50 characters")
    private String category;

    private LocalDate date;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    public UpdateRecordRequest() {}

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
