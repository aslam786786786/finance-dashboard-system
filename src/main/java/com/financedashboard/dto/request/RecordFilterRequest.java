package com.financedashboard.dto.request;

import java.time.LocalDate;

/**
 * Query parameters for filtering the financial records listing.
 * Every field is optional — null values are treated as "no filter".
 */
public class RecordFilterRequest {

    private String type;
    private String category;
    private LocalDate startDate;
    private LocalDate endDate;
    private String keyword;

    public RecordFilterRequest() {}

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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
