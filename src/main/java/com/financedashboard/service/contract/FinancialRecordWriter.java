package com.financedashboard.service.contract;

import com.financedashboard.dto.request.CreateRecordRequest;
import com.financedashboard.dto.request.UpdateRecordRequest;
import com.financedashboard.dto.response.FinancialRecordResponse;

/**
 * Write operations on financial records (ISP).
 * Only clients with mutation privileges - Admin and Analyst roles -
 * depend on this interface. Viewers never reference it.
 */
public interface FinancialRecordWriter {

    FinancialRecordResponse create(CreateRecordRequest request, String username);

    FinancialRecordResponse update(Long id, UpdateRecordRequest request);

    void delete(Long id);
 
    void restore(Long id);
}
