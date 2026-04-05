package com.financedashboard.service;

import com.financedashboard.domain.entity.FinancialRecord;
import com.financedashboard.domain.entity.User;
import com.financedashboard.domain.enums.RecordType;
import com.financedashboard.domain.enums.Role;
import com.financedashboard.dto.request.CreateRecordRequest;
import com.financedashboard.dto.request.RecordFilterRequest;
import com.financedashboard.dto.request.UpdateRecordRequest;
import com.financedashboard.dto.response.FinancialRecordResponse;
import com.financedashboard.exception.ResourceNotFoundException;
import com.financedashboard.mapper.FinancialRecordMapper;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.UserRepository;
import com.financedashboard.service.impl.FinancialRecordServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for FinancialRecordServiceImpl covering both
 * the FinancialRecordReader and FinancialRecordWriter contracts.
 */
@ExtendWith(MockitoExtension.class)
class FinancialRecordServiceTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FinancialRecordMapper recordMapper;

    @InjectMocks
    private FinancialRecordServiceImpl recordService;

    private User sampleUser;
    private FinancialRecord sampleRecord;
    private FinancialRecordResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleUser = new User("admin", "admin@test.com", "encoded", Role.ADMIN);
        sampleUser.setId(1L);

        sampleRecord = new FinancialRecord(
                new BigDecimal("1000.00"), RecordType.INCOME, "Salary",
                LocalDate.of(2025, 3, 1), "Monthly salary", sampleUser);
        sampleRecord.setId(1L);

        sampleResponse = new FinancialRecordResponse(
                1L, new BigDecimal("1000.00"), "INCOME", "Salary",
                LocalDate.of(2025, 3, 1), "Monthly salary", "admin", null, null);
    }

    @Test
    void findById_returnsRecord() {
        when(recordRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleRecord));
        when(recordMapper.toResponse(sampleRecord)).thenReturn(sampleResponse);

        FinancialRecordResponse result = recordService.findById(1L);

        assertNotNull(result);
        assertEquals("Salary", result.getCategory());
        assertEquals("INCOME", result.getType());
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(recordRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> recordService.findById(99L));
    }

    @Test
    void findAll_delegatesToRepository() {
        RecordFilterRequest filter = new RecordFilterRequest();
        Pageable pageable = PageRequest.of(0, 10);
        Page<FinancialRecord> page = new PageImpl<>(List.of(sampleRecord));

        when(recordRepository.findWithFilters(any(), any(), any(), any(), any(), eq(pageable)))
                .thenReturn(page);
        when(recordMapper.toResponse(sampleRecord)).thenReturn(sampleResponse);

        Page<FinancialRecordResponse> result = recordService.findAll(filter, pageable);

        assertEquals(1, result.getTotalElements());
        verify(recordRepository).findWithFilters(any(), any(), any(), any(), any(), eq(pageable));
    }

    @Test
    void create_savesAndReturns() {
        CreateRecordRequest request = new CreateRecordRequest(
                new BigDecimal("500.00"), "EXPENSE", "Food",
                LocalDate.of(2025, 3, 10), "Lunch");

        when(userRepository.findByUsernameAndDeletedFalse("admin"))
                .thenReturn(Optional.of(sampleUser));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(sampleRecord);
        when(recordMapper.toResponse(any(FinancialRecord.class))).thenReturn(sampleResponse);

        FinancialRecordResponse result = recordService.create(request, "admin");

        assertNotNull(result);
        verify(recordRepository).save(any(FinancialRecord.class));
    }

    @Test
    void create_throwsForMissingUser() {
        CreateRecordRequest request = new CreateRecordRequest(
                new BigDecimal("500.00"), "EXPENSE", "Food",
                LocalDate.of(2025, 3, 10), "Lunch");

        when(userRepository.findByUsernameAndDeletedFalse("ghost"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> recordService.create(request, "ghost"));
    }

    @Test
    void update_modifiesAndSaves() {
        UpdateRecordRequest request = new UpdateRecordRequest();
        request.setAmount(new BigDecimal("2000.00"));
        request.setCategory("Bonus");

        when(recordRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleRecord));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(sampleRecord);
        when(recordMapper.toResponse(any(FinancialRecord.class))).thenReturn(sampleResponse);

        FinancialRecordResponse result = recordService.update(1L, request);

        assertNotNull(result);
        assertEquals(new BigDecimal("2000.00"), sampleRecord.getAmount());
        assertEquals("Bonus", sampleRecord.getCategory());
        verify(recordRepository).save(sampleRecord);
    }

    @Test
    void delete_softDeletesRecord() {
        when(recordRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleRecord));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(sampleRecord);

        recordService.delete(1L);

        assertTrue(sampleRecord.isDeleted());
        verify(recordRepository).save(sampleRecord);
    }

    @Test
    void create_throwsOnInvalidType() {
        CreateRecordRequest request = new CreateRecordRequest(
                new BigDecimal("500.00"), "INVALID", "Food",
                LocalDate.of(2025, 3, 10), "Lunch");

        when(userRepository.findByUsernameAndDeletedFalse("admin"))
                .thenReturn(Optional.of(sampleUser));

        assertThrows(IllegalArgumentException.class,
                () -> recordService.create(request, "admin"));
    }

    @Test
    void restore_resetsDeletedFlag() {
        sampleRecord.setDeleted(true);
        when(recordRepository.findById(1L)).thenReturn(Optional.of(sampleRecord));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(sampleRecord);

        recordService.restore(1L);

        assertFalse(sampleRecord.isDeleted());
        verify(recordRepository).save(sampleRecord);
    }
}
