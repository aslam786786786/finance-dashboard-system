package com.financedashboard.service.impl;

import com.financedashboard.domain.entity.FinancialRecord;
import com.financedashboard.domain.enums.RecordType;
import com.financedashboard.dto.response.CategoryBreakdownResponse;
import com.financedashboard.dto.response.DashboardSummaryResponse;
import com.financedashboard.dto.response.FinancialRecordResponse;
import com.financedashboard.dto.response.MonthlyTrendResponse;
import com.financedashboard.mapper.FinancialRecordMapper;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.service.contract.DashboardSummaryProvider;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Computes aggregated financial analytics for the dashboard.
 * Kept separate from the record CRUD service since analytics
 * queries have different patterns and don't share any mutation logic.
 */
@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardSummaryProvider {

    private static final int RECENT_ACTIVITY_LIMIT = 10;

    private final FinancialRecordRepository recordRepository;
    private final FinancialRecordMapper recordMapper;

    public DashboardServiceImpl(FinancialRecordRepository recordRepository,
                                FinancialRecordMapper recordMapper) {
        this.recordRepository = recordRepository;
        this.recordMapper = recordMapper;
    }

    @Override
    public DashboardSummaryResponse getSummary() {
        BigDecimal totalIncome = recordRepository.sumByType(RecordType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(RecordType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);
        long totalRecords = recordRepository.countByDeletedFalse();

        List<FinancialRecord> recentEntities = recordRepository.findRecentRecords(
                PageRequest.of(0, RECENT_ACTIVITY_LIMIT));
        List<FinancialRecordResponse> recentActivity = recentEntities.stream()
                .map(recordMapper::toResponse)
                .collect(Collectors.toList());

        return new DashboardSummaryResponse(
                totalIncome, totalExpenses, netBalance, totalRecords, recentActivity);
    }

    @Override
    public List<CategoryBreakdownResponse> getCategoryBreakdown(String type) {
        RecordType recordType = parseTypeOrDefault(type);

        List<Object[]> results = recordRepository.sumByCategoryAndType(recordType);
        List<CategoryBreakdownResponse> breakdown = new ArrayList<>();

        for (Object[] row : results) {
            String category = (String) row[0];
            BigDecimal total = (BigDecimal) row[1];
            breakdown.add(new CategoryBreakdownResponse(category, total));
        }

        return breakdown;
    }

    @Override
    public List<MonthlyTrendResponse> getMonthlyTrends() {
        List<Object[]> rawTrends = recordRepository.monthlyTrends();

        // Group raw rows by (year, month) to merge income and expense into one response
        Map<String, MonthlyTrendBuilder> builderMap = new HashMap<>();

        for (Object[] row : rawTrends) {
            int year = (int) row[0];
            int month = (int) row[1];
            RecordType rowType = (RecordType) row[2];
            BigDecimal amount = (BigDecimal) row[3];

            String key = year + "-" + month;
            MonthlyTrendBuilder builder = builderMap.computeIfAbsent(
                    key, k -> new MonthlyTrendBuilder(year, month));

            if (rowType == RecordType.INCOME) {
                builder.income = builder.income.add(amount);
            } else {
                builder.expense = builder.expense.add(amount);
            }
        }

        return builderMap.values().stream()
                .map(MonthlyTrendBuilder::build)
                .sorted((a, b) -> {
                    int yearCmp = Integer.compare(b.getYear(), a.getYear());
                    return yearCmp != 0 ? yearCmp : Integer.compare(b.getMonth(), a.getMonth());
                })
                .collect(Collectors.toList());
    }



    private RecordType parseTypeOrDefault(String type) {
        if (type == null || type.isBlank()) {
            return RecordType.EXPENSE;
        }
        try {
            return RecordType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return RecordType.EXPENSE;
        }
    }

    /**
     * Mutable accumulator used while grouping monthly aggregation rows.
     */
    private static class MonthlyTrendBuilder {
        final int year;
        final int month;
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        MonthlyTrendBuilder(int year, int month) {
            this.year = year;
            this.month = month;
        }

        MonthlyTrendResponse build() {
            return new MonthlyTrendResponse(year, month, income, expense);
        }
    }
}
