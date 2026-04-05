package com.financedashboard.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Top-level dashboard summary containing headline financial metrics
 * and a snapshot of recent activity. This is the primary payload
 * returned to populate the frontend dashboard overview panel.
 */
public class DashboardSummaryResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private long totalRecords;
    private List<FinancialRecordResponse> recentActivity;

    public DashboardSummaryResponse() {}

    public DashboardSummaryResponse(BigDecimal totalIncome, BigDecimal totalExpenses,
                                    BigDecimal netBalance, long totalRecords,
                                    List<FinancialRecordResponse> recentActivity) {
        this.totalIncome = totalIncome;
        this.totalExpenses = totalExpenses;
        this.netBalance = netBalance;
        this.totalRecords = totalRecords;
        this.recentActivity = recentActivity;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome;
    }

    public BigDecimal getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(BigDecimal totalExpenses) {
        this.totalExpenses = totalExpenses;
    }

    public BigDecimal getNetBalance() {
        return netBalance;
    }

    public void setNetBalance(BigDecimal netBalance) {
        this.netBalance = netBalance;
    }

    public long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public List<FinancialRecordResponse> getRecentActivity() {
        return recentActivity;
    }

    public void setRecentActivity(List<FinancialRecordResponse> recentActivity) {
        this.recentActivity = recentActivity;
    }
}
