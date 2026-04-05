package com.financedashboard.mapper;

import com.financedashboard.domain.entity.FinancialRecord;
import com.financedashboard.dto.response.FinancialRecordResponse;
import org.springframework.stereotype.Component;

/**
 * Converts FinancialRecord entities to their DTO counterparts.
 * The createdBy relationship is flattened to just the username string,
 * preventing deep object graphs in the JSON output.
 */
@Component
public class FinancialRecordMapper {

    /**
     * Maps a FinancialRecord entity to its external DTO representation.
     */
    public FinancialRecordResponse toResponse(FinancialRecord record) {
        if (record == null) {
            return null;
        }

        FinancialRecordResponse response = new FinancialRecordResponse();
        response.setId(record.getId());
        response.setAmount(record.getAmount());
        response.setType(record.getType().name());
        response.setCategory(record.getCategory());
        response.setDate(record.getDate());
        response.setDescription(record.getDescription());
        response.setCreatedAt(record.getCreatedAt());
        response.setUpdatedAt(record.getUpdatedAt());

        if (record.getCreatedBy() != null) {
            response.setCreatedByUsername(record.getCreatedBy().getUsername());
        }

        return response;
    }
}
