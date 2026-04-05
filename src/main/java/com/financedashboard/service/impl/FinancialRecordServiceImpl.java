package com.financedashboard.service.impl;

import com.financedashboard.domain.entity.FinancialRecord;
import com.financedashboard.domain.entity.User;
import com.financedashboard.domain.enums.RecordType;
import com.financedashboard.dto.request.CreateRecordRequest;
import com.financedashboard.dto.request.RecordFilterRequest;
import com.financedashboard.dto.request.UpdateRecordRequest;
import com.financedashboard.dto.response.FinancialRecordResponse;
import com.financedashboard.exception.ResourceNotFoundException;
import com.financedashboard.mapper.FinancialRecordMapper;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.UserRepository;
import com.financedashboard.service.contract.FinancialRecordReader;
import com.financedashboard.service.contract.FinancialRecordWriter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Core service for financial record operations - handles both
 * reading (list, filter, get by ID) and writing (create, update, delete).
 * Implements two separate interfaces so that consumers who only need
 * read access don't have to depend on write methods.
 */
@Service
@Transactional
public class FinancialRecordServiceImpl implements FinancialRecordReader, FinancialRecordWriter {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;
    private final FinancialRecordMapper recordMapper;

    public FinancialRecordServiceImpl(FinancialRecordRepository recordRepository,
                                      UserRepository userRepository,
                                      FinancialRecordMapper recordMapper) {
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
        this.recordMapper = recordMapper;
    }

    // ========================
    //  FinancialRecordReader
    // ========================

    @Override
    @Transactional(readOnly = true)
    public FinancialRecordResponse findById(Long id) {
        FinancialRecord record = findActiveRecordOrThrow(id);
        return recordMapper.toResponse(record);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FinancialRecordResponse> findAll(RecordFilterRequest filter, Pageable pageable) {
        RecordType type = parseRecordType(filter.getType());
        String category = normalizeFilter(filter.getCategory());
        String keyword = normalizeFilter(filter.getKeyword());

        Page<FinancialRecord> page = recordRepository.findWithFilters(
                type, category, filter.getStartDate(), filter.getEndDate(),
                keyword, pageable);

        return page.map(recordMapper::toResponse);
    }

    // ========================
    //  FinancialRecordWriter
    // ========================

    @Override
    public FinancialRecordResponse create(CreateRecordRequest request, String username) {
        User creator = userRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        RecordType type = parseRecordTypeStrict(request.getType());

        FinancialRecord record = new FinancialRecord();
        record.setAmount(request.getAmount());
        record.setType(type);
        record.setCategory(request.getCategory().trim());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());
        record.setCreatedBy(creator);

        FinancialRecord saved = recordRepository.save(record);
        return recordMapper.toResponse(saved);
    }

    @Override
    public FinancialRecordResponse update(Long id, UpdateRecordRequest request) {
        FinancialRecord record = findActiveRecordOrThrow(id);

        if (request.getAmount() != null) {
            record.setAmount(request.getAmount());
        }
        if (request.getType() != null && !request.getType().isBlank()) {
            record.setType(parseRecordTypeStrict(request.getType()));
        }
        if (request.getCategory() != null && !request.getCategory().isBlank()) {
            record.setCategory(request.getCategory().trim());
        }
        if (request.getDate() != null) {
            record.setDate(request.getDate());
        }
        if (request.getDescription() != null) {
            record.setDescription(request.getDescription());
        }

        FinancialRecord saved = recordRepository.save(record);
        return recordMapper.toResponse(saved);
    }

    @Override
    public void delete(Long id) {
        FinancialRecord record = findActiveRecordOrThrow(id);
        record.setDeleted(true);
        recordRepository.save(record);
    }

    @Override
    public void restore(Long id) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", "id", id));
        record.setDeleted(false);
        recordRepository.save(record);
    }

    // ========================
    //  Internal helpers
    // ========================

    private FinancialRecord findActiveRecordOrThrow(Long id) {
        return recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Financial record", "id", id));
    }

    /**
     * Parses a filter string into RecordType. Returns null when the
     * input is blank, signalling "no filter" to the repository query.
     */
    private RecordType parseRecordType(String typeStr) {
        if (typeStr == null || typeStr.isBlank()) {
            return null;
        }
        try {
            return RecordType.valueOf(typeStr.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /**
     * Strict parsing for create/update - throws if the value is invalid.
     */
    private RecordType parseRecordTypeStrict(String typeStr) {
        try {
            return RecordType.valueOf(typeStr.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid record type: '" + typeStr + "'. Must be INCOME or EXPENSE");
        }
    }

    private String normalizeFilter(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
