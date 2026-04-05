package com.financedashboard.repository;

import com.financedashboard.domain.entity.FinancialRecord;
import com.financedashboard.domain.enums.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Data access contract for FinancialRecord entities.
 * Provides filtered queries, aggregation methods for dashboard analytics,
 * and pagination support. All queries honour the soft-delete flag.
 */
@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);

    /**
     * Filtered, paginated search across non-deleted records.
     * Every filter parameter is optional - null values are treated as wildcards.
     */
    @Query("SELECT r FROM FinancialRecord r WHERE r.deleted = false " +
           "AND (:type IS NULL OR r.type = :type) " +
           "AND (:category IS NULL OR r.category = :category) " +
           "AND (:startDate IS NULL OR r.date >= :startDate) " +
           "AND (:endDate IS NULL OR r.date <= :endDate) " +
           "AND (:keyword IS NULL OR LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<FinancialRecord> findWithFilters(
            @Param("type") RecordType type,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("keyword") String keyword,
            Pageable pageable);

    /** Aggregate the total amount for a given record type. */
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r " +
           "WHERE r.deleted = false AND r.type = :type")
    BigDecimal sumByType(@Param("type") RecordType type);

    /** Category-level aggregation: returns category name and total amount pairs. */
    @Query("SELECT r.category, SUM(r.amount) FROM FinancialRecord r " +
           "WHERE r.deleted = false AND r.type = :type " +
           "GROUP BY r.category ORDER BY SUM(r.amount) DESC")
    List<Object[]> sumByCategoryAndType(@Param("type") RecordType type);

    /** Monthly aggregation for trend analysis: returns year, month, type, and total. */
    @Query("SELECT YEAR(r.date), MONTH(r.date), r.type, SUM(r.amount) " +
           "FROM FinancialRecord r WHERE r.deleted = false " +
           "GROUP BY YEAR(r.date), MONTH(r.date), r.type " +
           "ORDER BY YEAR(r.date) DESC, MONTH(r.date) DESC")
    List<Object[]> monthlyTrends();

    /** Most recently created records for the activity feed. */
    @Query("SELECT r FROM FinancialRecord r WHERE r.deleted = false " +
           "ORDER BY r.createdAt DESC")
    List<FinancialRecord> findRecentRecords(Pageable pageable);

    /** Count of active (non-deleted) records. */
    long countByDeletedFalse();

    /** Distinct category names for filter dropdowns. */
    @Query("SELECT DISTINCT r.category FROM FinancialRecord r WHERE r.deleted = false ORDER BY r.category")
    List<String> findDistinctCategories();
}
