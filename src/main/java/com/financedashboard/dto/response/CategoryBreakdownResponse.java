package com.financedashboard.dto.response;

import java.math.BigDecimal;

/**
 * Represents the total amount associated with a single financial category.
 * Used in the dashboard to display category-wise spending or income breakdowns.
 */
public class CategoryBreakdownResponse {

    private String category;
    private BigDecimal totalAmount;

    public CategoryBreakdownResponse() {}

    public CategoryBreakdownResponse(String category, BigDecimal totalAmount) {
        this.category = category;
        this.totalAmount = totalAmount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
