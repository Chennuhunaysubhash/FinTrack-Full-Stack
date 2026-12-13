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
import com.fintrack.transaction.dto.TransactionRequest;
import com.fintrack.transaction.mapper.TransactionMapper;
import com.fintrack.transaction.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RecurringPaymentService {

    private final RecurringPaymentRepository recurringPaymentRepository;
    private final RecurringPaymentOccurrenceRepository occurrenceRepository;
    private final RecurringPaymentMapper recurringPaymentMapper;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    public RecurringPaymentService(RecurringPaymentRepository recurringPaymentRepository,
                                   RecurringPaymentOccurrenceRepository occurrenceRepository,
                                   RecurringPaymentMapper recurringPaymentMapper,
                                   TransactionRepository transactionRepository,
                                   TransactionMapper transactionMapper) {
        this.recurringPaymentRepository = recurringPaymentRepository;
        this.occurrenceRepository = occurrenceRepository;
        this.recurringPaymentMapper = recurringPaymentMapper;
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
    }

    public RecurringPaymentResponse createRecurringPayment(RecurringPaymentRequest request, String userId) {
        RecurringPayment recurringPayment = recurringPaymentMapper.toDocument(request, userId);
        RecurringPayment saved = recurringPaymentRepository.save(recurringPayment);
        return recurringPaymentMapper.toResponse(saved);
    }

    public Optional<RecurringPaymentResponse> getRecurringPayment(String id, String userId) {
        return recurringPaymentRepository.findByIdAndUserId(id, userId)
                .map(recurringPaymentMapper::toResponse);
    }

    public Page<RecurringPaymentResponse> getRecurringPayments(String userId, Pageable pageable) {
        return recurringPaymentRepository.findByUserId(userId, pageable)
                .map(recurringPaymentMapper::toResponse);
    }

    public Page<RecurringPaymentResponse> getRecurringPaymentsByStatus(String userId, String status, Pageable pageable) {
        return recurringPaymentRepository.findByUserIdAndStatus(userId, status, pageable)
                .map(recurringPaymentMapper::toResponse);
    }

    public Page<RecurringPaymentResponse> getRecurringPaymentsByFrequency(String userId, Frequency frequency, Pageable pageable) {
        return recurringPaymentRepository.findByUserIdAndFrequency(userId, frequency, pageable)
                .map(recurringPaymentMapper::toResponse);
    }

    public Optional<RecurringPaymentResponse> updateRecurringPayment(String id, String userId, RecurringPaymentUpdateRequest request) {
        Optional<RecurringPayment> existing = recurringPaymentRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        RecurringPayment recurringPayment = existing.get();
        recurringPaymentMapper.updateDocumentFromRequest(recurringPayment, request);
        RecurringPayment saved = recurringPaymentRepository.save(recurringPayment);
        return Optional.of(recurringPaymentMapper.toResponse(saved));
    }

    public boolean deleteRecurringPayment(String id, String userId) {
        if (!recurringPaymentRepository.existsByIdAndUserId(id, userId)) {
            return false;
        }
        recurringPaymentRepository.deleteByIdAndUserId(id, userId);
        return true;
    }

    public boolean recurringPaymentExists(String id, String userId) {
        return recurringPaymentRepository.existsByIdAndUserId(id, userId);
    }

    public void pauseRecurringPayment(String id, String userId) {
        Optional<RecurringPayment> existing = recurringPaymentRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Recurring payment not found or access denied");
        }
        RecurringPayment recurringPayment = existing.get();
        recurringPayment.setStatus("PAUSED");
        recurringPayment.setUpdatedAt(java.time.Instant.now());
        recurringPaymentRepository.save(recurringPayment);
    }

    public void resumeRecurringPayment(String id, String userId) {
        Optional<RecurringPayment> existing = recurringPaymentRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Recurring payment not found or access denied");
        }
        RecurringPayment recurringPayment = existing.get();
        recurringPayment.setStatus("ACTIVE");
        recurringPayment.setUpdatedAt(java.time.Instant.now());
        recurringPaymentRepository.save(recurringPayment);
    }

    @Transactional
    public void processDuePayments(LocalDate asOfDate) {
        List<RecurringPayment> duePayments = recurringPaymentRepository
                .findByStatusAndNextPaymentDateLessThanEqual("ACTIVE", asOfDate);

        for (RecurringPayment payment : duePayments) {
            processSinglePayment(payment, asOfDate);
        }
    }

    private void processSinglePayment(RecurringPayment payment, LocalDate occurrenceDate) {
        if (occurrenceRepository.existsByRecurringPaymentIdAndOccurrenceDate(
                payment.getId(), occurrenceDate)) {
            return;
        }

        TransactionRequest request = new TransactionRequest(
                TransactionType.EXPENSE.name(),
                payment.getAmount(),
                payment.getCurrency().name(),
                null,
                payment.getDescription(),
                "RECURRING",
                occurrenceDate
        );

        Transaction transaction = transactionMapper.toDocument(request, payment.getUserId());
        Transaction saved = transactionRepository.save(transaction);

        RecurringPaymentOccurrence occurrence = new RecurringPaymentOccurrence(
                payment.getId(),
                occurrenceDate,
                saved.getId()
        );
        occurrenceRepository.save(occurrence);

        LocalDate nextDate = calculateNextPaymentDate(payment.getFrequency(), occurrenceDate);
        payment.setNextPaymentDate(nextDate);
        payment.setUpdatedAt(java.time.Instant.now());
        recurringPaymentRepository.save(payment);
    }

    private LocalDate calculateNextPaymentDate(Frequency frequency, LocalDate currentDate) {
        return switch (frequency) {
            case DAILY -> currentDate.plusDays(1);
            case WEEKLY -> currentDate.plusWeeks(1);
            case MONTHLY -> currentDate.plusMonths(1);
            case QUARTERLY -> currentDate.plusMonths(3);
            case YEARLY -> currentDate.plusYears(1);
        };
    }
}
