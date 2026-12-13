package com.fintrack.recurring.service;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.Frequency;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.recurring.document.RecurringPayment;
import com.fintrack.recurring.document.RecurringPaymentOccurrence;
import com.fintrack.recurring.dto.RecurringPaymentRequest;
import com.fintrack.recurring.dto.RecurringPaymentResponse;
import com.fintrack.recurring.dto.RecurringPaymentUpdateRequest;
import com.fintrack.recurring.mapper.RecurringPaymentMapper;
import com.fintrack.recurring.repository.RecurringPaymentOccurrenceRepository;
import com.fintrack.recurring.repository.RecurringPaymentRepository;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.mapper.TransactionMapper;
import com.fintrack.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RecurringPaymentServiceTest {

    private RecurringPaymentRepository recurringPaymentRepository;
    private RecurringPaymentOccurrenceRepository occurrenceRepository;
    private RecurringPaymentMapper recurringPaymentMapper;
    private TransactionRepository transactionRepository;
    private TransactionMapper transactionMapper;
    private RecurringPaymentService recurringPaymentService;

    @BeforeEach
    void setUp() {
        recurringPaymentRepository = mock(RecurringPaymentRepository.class);
        occurrenceRepository = mock(RecurringPaymentOccurrenceRepository.class);
        recurringPaymentMapper = mock(RecurringPaymentMapper.class);
        transactionRepository = mock(TransactionRepository.class);
        transactionMapper = mock(TransactionMapper.class);
        recurringPaymentService = new RecurringPaymentService(
                recurringPaymentRepository, occurrenceRepository, recurringPaymentMapper,
                transactionRepository, transactionMapper);
    }

    @Test
    void createRecurringPayment_shouldCreateAndReturnResponse() {
        String userId = "user1";
        RecurringPaymentRequest request = new RecurringPaymentRequest(
                "House Rent",
                new BigDecimal("8500.00"),
                "INR",
                "MONTHLY",
                LocalDate.of(2027, 1, 1),
                "ACTIVE"
        );
        RecurringPayment document = new RecurringPayment(userId, "House Rent",
                new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                LocalDate.of(2027, 1, 1), "ACTIVE");
        document.setId("rp1");
        RecurringPayment saved = new RecurringPayment(userId, "House Rent",
                new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                LocalDate.of(2027, 1, 1), "ACTIVE");
        saved.setId("rp1");

        when(recurringPaymentMapper.toDocument(request, userId)).thenReturn(document);
        when(recurringPaymentRepository.save(document)).thenReturn(saved);
        when(recurringPaymentMapper.toResponse(saved)).thenReturn(
                new RecurringPaymentResponse("rp1", userId, "House Rent",
                        new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                        LocalDate.of(2027, 1, 1), "ACTIVE", null, null));

        RecurringPaymentResponse response = recurringPaymentService.createRecurringPayment(request, userId);

        assertNotNull(response);
        assertEquals("rp1", response.id());
        assertEquals(userId, response.userId());
        assertEquals(Frequency.MONTHLY, response.frequency());
        verify(recurringPaymentRepository).save(document);
    }

    @Test
    void getRecurringPayment_shouldReturnWhenOwner() {
        String userId = "user1";
        String id = "rp1";
        RecurringPayment document = new RecurringPayment(userId, "House Rent",
                new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                LocalDate.of(2027, 1, 1), "ACTIVE");
        document.setId(id);

        when(recurringPaymentRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.of(document));
        when(recurringPaymentMapper.toResponse(document)).thenReturn(
                new RecurringPaymentResponse(id, userId, "House Rent",
                        new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                        LocalDate.of(2027, 1, 1), "ACTIVE", null, null));

        Optional<RecurringPaymentResponse> result = recurringPaymentService.getRecurringPayment(id, userId);

        assertTrue(result.isPresent());
        assertEquals(id, result.get().id());
    }

    @Test
    void getRecurringPayment_shouldReturnEmptyWhenNotOwner() {
        String userId = "user1";
        String id = "rp1";

        when(recurringPaymentRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.empty());

        Optional<RecurringPaymentResponse> result = recurringPaymentService.getRecurringPayment(id, userId);

        assertFalse(result.isPresent());
    }

    @Test
    void getRecurringPayments_shouldReturnPageForUser() {
        String userId = "user1";
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 20);
        RecurringPayment document = new RecurringPayment(userId, "House Rent",
                new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                LocalDate.of(2027, 1, 1), "ACTIVE");
        document.setId("rp1");
        org.springframework.data.domain.Page<RecurringPayment> page =
                new org.springframework.data.domain.PageImpl<>(List.of(document), pageable, 1);

        when(recurringPaymentRepository.findByUserId(userId, pageable)).thenReturn(page);
        when(recurringPaymentMapper.toResponse(document)).thenReturn(
                new RecurringPaymentResponse("rp1", userId, "House Rent",
                        new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                        LocalDate.of(2027, 1, 1), "ACTIVE", null, null));

        org.springframework.data.domain.Page<RecurringPaymentResponse> result =
                recurringPaymentService.getRecurringPayments(userId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        verify(recurringPaymentRepository).findByUserId(userId, pageable);
    }

    @Test
    void updateRecurringPayment_shouldUpdateAndReturnResponse() {
        String userId = "user1";
        String id = "rp1";
        RecurringPayment existing = new RecurringPayment(userId, "House Rent",
                new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                LocalDate.of(2027, 1, 1), "ACTIVE");
        existing.setId(id);

        RecurringPaymentUpdateRequest request = new RecurringPaymentUpdateRequest(
                "House Rent (Updated)",
                new BigDecimal("9000.00"),
                "INR",
                "MONTHLY",
                LocalDate.of(2027, 2, 1),
                "ACTIVE"
        );
        RecurringPayment updated = new RecurringPayment(userId, "House Rent (Updated)",
                new BigDecimal("9000.00"), Currency.INR, Frequency.MONTHLY,
                LocalDate.of(2027, 2, 1), "ACTIVE");
        updated.setId(id);

        when(recurringPaymentRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.of(existing));
        when(recurringPaymentRepository.save(any(RecurringPayment.class))).thenReturn(updated);
        when(recurringPaymentMapper.toResponse(updated)).thenReturn(
                new RecurringPaymentResponse(id, userId, "House Rent (Updated)",
                        new BigDecimal("9000.00"), Currency.INR, Frequency.MONTHLY,
                        LocalDate.of(2027, 2, 1), "ACTIVE", null, null));

        Optional<RecurringPaymentResponse> result = recurringPaymentService.updateRecurringPayment(id, userId, request);

        assertTrue(result.isPresent());
        assertEquals(new BigDecimal("9000.00"), result.get().amount());
    }

    @Test
    void deleteRecurringPayment_shouldReturnTrueWhenDeleted() {
        String userId = "user1";
        String id = "rp1";

        when(recurringPaymentRepository.existsByIdAndUserId(id, userId)).thenReturn(true);

        boolean result = recurringPaymentService.deleteRecurringPayment(id, userId);

        assertTrue(result);
        verify(recurringPaymentRepository).deleteByIdAndUserId(id, userId);
    }

    @Test
    void deleteRecurringPayment_shouldReturnFalseWhenNotOwner() {
        String userId = "user1";
        String id = "rp1";

        when(recurringPaymentRepository.existsByIdAndUserId(id, userId)).thenReturn(false);

        boolean result = recurringPaymentService.deleteRecurringPayment(id, userId);

        assertFalse(result);
        verify(recurringPaymentRepository, never()).deleteByIdAndUserId(anyString(), anyString());
    }

    @Test
    void pauseRecurringPayment_shouldSetStatusPaused() {
        String userId = "user1";
        String id = "rp1";
        RecurringPayment document = new RecurringPayment(userId, "House Rent",
                new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                LocalDate.of(2027, 1, 1), "ACTIVE");
        document.setId(id);

        when(recurringPaymentRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.of(document));
        when(recurringPaymentRepository.save(any(RecurringPayment.class))).thenReturn(document);

        recurringPaymentService.pauseRecurringPayment(id, userId);

        assertEquals("PAUSED", document.getStatus());
        verify(recurringPaymentRepository).save(document);
    }

    @Test
    void resumeRecurringPayment_shouldSetStatusActive() {
        String userId = "user1";
        String id = "rp1";
        RecurringPayment document = new RecurringPayment(userId, "House Rent",
                new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                LocalDate.of(2027, 1, 1), "PAUSED");
        document.setId(id);

        when(recurringPaymentRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.of(document));
        when(recurringPaymentRepository.save(any(RecurringPayment.class))).thenReturn(document);

        recurringPaymentService.resumeRecurringPayment(id, userId);

        assertEquals("ACTIVE", document.getStatus());
        verify(recurringPaymentRepository).save(document);
    }

    @Test
    void processDuePayments_shouldProcessActiveDuePayments() {
        LocalDate asOfDate = LocalDate.of(2026, 12, 10);
        String userId = "user1";
        String rpId = "rp1";
        RecurringPayment payment = new RecurringPayment(userId, "House Rent",
                new BigDecimal("8500.00"), Currency.INR, Frequency.MONTHLY,
                LocalDate.of(2026, 12, 10), "ACTIVE");
        payment.setId(rpId);

        when(recurringPaymentRepository.findByStatusAndNextPaymentDateLessThanEqual("ACTIVE", asOfDate))
                .thenReturn(List.of(payment));
        when(occurrenceRepository.existsByRecurringPaymentIdAndOccurrenceDate(rpId, asOfDate))
                .thenReturn(false);

        Transaction transaction = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("8500.00"), null, null, "House Rent", "RECURRING", asOfDate);
        transaction.setId("txn1");
        when(transactionMapper.toDocument(any(), anyString())).thenReturn(transaction);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        recurringPaymentService.processDuePayments(asOfDate);

        verify(occurrenceRepository).save(any(RecurringPaymentOccurrence.class));
        verify(recurringPaymentRepository).save(payment);
        assertNotEquals(LocalDate.of(2026, 12, 10), payment.getNextPaymentDate());
    }
}
