package com.financedashboard.controller;

import com.financedashboard.domain.enums.Role;
import com.financedashboard.dto.request.CreateRecordRequest;
import com.financedashboard.dto.request.RecordFilterRequest;
import com.financedashboard.dto.request.UpdateRecordRequest;
import com.financedashboard.dto.response.ApiResponse;
import com.financedashboard.dto.response.FinancialRecordResponse;
import com.financedashboard.exception.AccessDeniedException;
import com.financedashboard.service.contract.FinancialRecordReader;
import com.financedashboard.service.contract.FinancialRecordWriter;
import com.financedashboard.service.security.AccessPolicy;
import com.financedashboard.service.security.AccessPolicyFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;

/**
 * CRUD endpoints for financial records with role-based access checks.
 * Read operations use FinancialRecordReader, write operations use
 * FinancialRecordWriter - this way the controller clearly separates
 * what each type of user is allowed to do.
 */
@RestController
@RequestMapping("/api/records")
@Tag(name = "Financial Records", description = "CRUD and search for financial entries")
public class FinancialRecordController {

    private final FinancialRecordReader recordReader;
    private final FinancialRecordWriter recordWriter;
    private final AccessPolicyFactory policyFactory;

    public FinancialRecordController(FinancialRecordReader recordReader,
                                     FinancialRecordWriter recordWriter,
                                     AccessPolicyFactory policyFactory) {
        this.recordReader = recordReader;
        this.recordWriter = recordWriter;
        this.policyFactory = policyFactory;
    }

    @GetMapping
    @Operation(summary = "List financial records with optional filters and pagination")
    public ResponseEntity<ApiResponse<Page<FinancialRecordResponse>>> getRecords(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Authentication authentication) {

        enforceReadAccess(authentication);

        RecordFilterRequest filter = new RecordFilterRequest();
        filter.setType(type);
        filter.setCategory(category);
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
        filter.setKeyword(keyword);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        // TODO: cap max page size to prevent huge queries (e.g. size=10000)
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<FinancialRecordResponse> records = recordReader.findAll(filter, pageable);
        return ResponseEntity.ok(ApiResponse.success("Records retrieved", records));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single financial record by ID")
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> getRecordById(
            @PathVariable Long id, Authentication authentication) {

        enforceReadAccess(authentication);
        FinancialRecordResponse record = recordReader.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Record retrieved", record));
    }

    @PostMapping
    @Operation(summary = "Create a new financial record (Admin or Analyst)")
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> createRecord(
            @Valid @RequestBody CreateRecordRequest request,
            Authentication authentication) {

        enforceWriteAccess(authentication);
        String username = authentication.getName();
        FinancialRecordResponse created = recordWriter.create(request, username);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Record created", created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing financial record (Admin only)")
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRecordRequest request,
            Authentication authentication) {

        enforceWriteAccess(authentication);
        FinancialRecordResponse updated = recordWriter.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Record updated", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a financial record (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteRecord(
            @PathVariable Long id, Authentication authentication) {

        enforceDeleteAccess(authentication);
        recordWriter.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Record deleted", null));
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restore a previously soft-deleted financial record")
    public ResponseEntity<ApiResponse<Void>> restoreRecord(
            @PathVariable Long id, Authentication authentication) {

        enforceRestoreAccess(authentication);
        recordWriter.restore(id);
        return ResponseEntity.ok(ApiResponse.success("Record restored", null));
    }


    // Private shared methods for permissions

    private void enforceReadAccess(Authentication authentication) {
        AccessPolicy policy = resolvePolicy(authentication);
        if (!policy.canReadRecords()) {
            throw new AccessDeniedException(extractRole(authentication), "read records");
        }
    }

    private void enforceWriteAccess(Authentication authentication) {
        AccessPolicy policy = resolvePolicy(authentication);
        if (!policy.canWriteRecords()) {
            throw new AccessDeniedException(extractRole(authentication), "create or update records");
        }
    }

    private void enforceDeleteAccess(Authentication authentication) {
        AccessPolicy policy = resolvePolicy(authentication);
        if (!policy.canDeleteRecords()) {
            throw new AccessDeniedException(extractRole(authentication), "delete records");
        }
    }

    private void enforceRestoreAccess(Authentication authentication) {
        AccessPolicy policy = resolvePolicy(authentication);
        if (!policy.canRestoreRecords()) {
            throw new AccessDeniedException(extractRole(authentication), "restore records");
        }
    }

    private AccessPolicy resolvePolicy(Authentication authentication) {
        String roleStr = extractRole(authentication);
        Role role = Role.valueOf(roleStr);
        return policyFactory.getPolicy(role);
    }

    private String extractRole(Authentication authentication) {
        return authentication.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");
    }
}
