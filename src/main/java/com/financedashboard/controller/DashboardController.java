package com.financedashboard.controller;

import com.financedashboard.domain.enums.Role;
import com.financedashboard.dto.response.ApiResponse;
import com.financedashboard.dto.response.CategoryBreakdownResponse;
import com.financedashboard.dto.response.DashboardSummaryResponse;
import com.financedashboard.dto.response.MonthlyTrendResponse;
import com.financedashboard.exception.AccessDeniedException;
import com.financedashboard.service.contract.DashboardSummaryProvider;
import com.financedashboard.service.security.AccessPolicy;
import com.financedashboard.service.security.AccessPolicyFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 * Analytics endpoints for the frontend dashboard.
 * Returns aggregated totals, category breakdowns, and monthly trends.
 */
@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Aggregated analytics for the dashboard overview")
public class DashboardController {

    private final DashboardSummaryProvider dashboardProvider;
    private final AccessPolicyFactory policyFactory;

    public DashboardController(DashboardSummaryProvider dashboardProvider,
                               AccessPolicyFactory policyFactory) {
        this.dashboardProvider = dashboardProvider;
        this.policyFactory = policyFactory;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get total income, expenses, net balance, and recent activity")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary(
            Authentication authentication) {

        enforceDashboardAccess(authentication);
        DashboardSummaryResponse summary = dashboardProvider.getSummary();
        return ResponseEntity.ok(ApiResponse.success("Dashboard summary retrieved", summary));
    }

    @GetMapping("/categories")
    @Operation(summary = "Get category-wise breakdown of income or expenses")
    public ResponseEntity<ApiResponse<List<CategoryBreakdownResponse>>> getCategoryBreakdown(
            @RequestParam(defaultValue = "EXPENSE") String type,
            Authentication authentication) {

        enforceDashboardAccess(authentication);
        List<CategoryBreakdownResponse> breakdown = dashboardProvider.getCategoryBreakdown(type);
        return ResponseEntity.ok(ApiResponse.success("Category breakdown retrieved", breakdown));
    }

    @GetMapping("/trends")
    @Operation(summary = "Get monthly income and expense trends")
    public ResponseEntity<ApiResponse<List<MonthlyTrendResponse>>> getMonthlyTrends(
            Authentication authentication) {

        enforceDashboardAccess(authentication);
        List<MonthlyTrendResponse> trends = dashboardProvider.getMonthlyTrends();
        return ResponseEntity.ok(ApiResponse.success("Monthly trends retrieved", trends));
    }


    // Permission checks

    private void enforceDashboardAccess(Authentication authentication) {
        String roleStr = authentication.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");
        Role role = Role.valueOf(roleStr);
        AccessPolicy policy = policyFactory.getPolicy(role);

        if (!policy.canAccessDashboard()) {
            throw new AccessDeniedException(roleStr, "access dashboard");
        }
    }
}
