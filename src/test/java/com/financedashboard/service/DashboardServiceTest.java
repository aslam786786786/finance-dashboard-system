package com.financedashboard.service;

import com.financedashboard.domain.enums.RecordType;
import com.financedashboard.dto.response.CategoryBreakdownResponse;
import com.financedashboard.dto.response.DashboardSummaryResponse;
import com.financedashboard.dto.response.MonthlyTrendResponse;
import com.financedashboard.mapper.FinancialRecordMapper;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.service.impl.DashboardServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for DashboardServiceImpl verifying aggregation logic.
 */
@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @Mock
    private FinancialRecordMapper recordMapper;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @Test
    void getSummary_computesNetBalance() {
        when(recordRepository.sumByType(RecordType.INCOME))
                .thenReturn(new BigDecimal("10000.00"));
        when(recordRepository.sumByType(RecordType.EXPENSE))
                .thenReturn(new BigDecimal("3500.00"));
        when(recordRepository.countByDeletedFalse()).thenReturn(15L);
        when(recordRepository.findRecentRecords(any(PageRequest.class)))
                .thenReturn(Collections.emptyList());

        DashboardSummaryResponse summary = dashboardService.getSummary();

        assertEquals(new BigDecimal("10000.00"), summary.getTotalIncome());
        assertEquals(new BigDecimal("3500.00"), summary.getTotalExpenses());
        assertEquals(new BigDecimal("6500.00"), summary.getNetBalance());
        assertEquals(15L, summary.getTotalRecords());
    }

    @Test
    void getCategoryBreakdown_returnsCategoryTotals() {
        List<Object[]> mockData = List.of(
                new Object[]{"Rent", new BigDecimal("3600.00")},
                new Object[]{"Food", new BigDecimal("500.00")}
        );
        when(recordRepository.sumByCategoryAndType(RecordType.EXPENSE)).thenReturn(mockData);

        List<CategoryBreakdownResponse> result =
                dashboardService.getCategoryBreakdown("EXPENSE");

        assertEquals(2, result.size());
        assertEquals("Rent", result.get(0).getCategory());
        assertEquals(new BigDecimal("3600.00"), result.get(0).getTotalAmount());
    }

    @Test
    void getMonthlyTrends_mergesRows() {
        List<Object[]> mockData = List.of(
                new Object[]{2025, 3, RecordType.INCOME, new BigDecimal("5000.00")},
                new Object[]{2025, 3, RecordType.EXPENSE, new BigDecimal("2000.00")},
                new Object[]{2025, 2, RecordType.INCOME, new BigDecimal("5200.00")}
        );
        when(recordRepository.monthlyTrends()).thenReturn(mockData);

        List<MonthlyTrendResponse> trends = dashboardService.getMonthlyTrends();

        assertFalse(trends.isEmpty());
        // March should have both income and expense merged
        MonthlyTrendResponse march = trends.stream()
                .filter(t -> t.getMonth() == 3 && t.getYear() == 2025)
                .findFirst().orElseThrow();
        assertEquals(new BigDecimal("5000.00"), march.getTotalIncome());
        assertEquals(new BigDecimal("2000.00"), march.getTotalExpenses());
        assertEquals(new BigDecimal("3000.00"), march.getNetAmount());
    }
}
