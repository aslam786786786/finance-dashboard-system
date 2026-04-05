package com.financedashboard.service.contract;

import com.financedashboard.dto.response.CategoryBreakdownResponse;
import com.financedashboard.dto.response.DashboardSummaryResponse;
import com.financedashboard.dto.response.MonthlyTrendResponse;
import java.util.List;

/**
 * Provides aggregated analytics data for the dashboard.
 * This interface is separated from the record CRUD interfaces (ISP)
 * because the dashboard has fundamentally different data needs:
 * it reads aggregated summaries rather than individual records.
 */
public interface DashboardSummaryProvider {

    DashboardSummaryResponse getSummary();

    List<CategoryBreakdownResponse> getCategoryBreakdown(String type);

    List<MonthlyTrendResponse> getMonthlyTrends();
}
