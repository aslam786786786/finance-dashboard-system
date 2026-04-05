package com.financedashboard.service.contract;

import com.financedashboard.dto.request.RecordFilterRequest;
import com.financedashboard.dto.response.FinancialRecordResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Read-only operations on financial records (ISP).
 * Clients that only need to display records — such as the Viewer role —
 * depend on this narrow interface rather than the full read-write contract.
 */
public interface FinancialRecordReader {

    FinancialRecordResponse findById(Long id);

    Page<FinancialRecordResponse> findAll(RecordFilterRequest filter, Pageable pageable);
}
