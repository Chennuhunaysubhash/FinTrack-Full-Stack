package com.fintrack.transaction.service;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.transaction.dto.TransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.dto.TransactionUpdateRequest;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.mapper.TransactionMapper;
import com.fintrack.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

class TransactionServiceTest {

    private TransactionRepository transactionRepository;
    private TransactionMapper transactionMapper;
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);
        transactionMapper = mock(TransactionMapper.class);
        transactionService = new TransactionService(transactionRepository, transactionMapper);
    }

    @Test
    void createTransaction_shouldCreateAndReturnResponse() {
        String userId = "user1";
        TransactionRequest request = new TransactionRequest(
                "EXPENSE",
                new BigDecimal("1500.00"),
                "INR",
                "cat1",
                "Restaurant",
                "UPI",
                LocalDate.of(2026, 12, 10)
        );
        Transaction document = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("1500.00"), Currency.INR, "cat1",
                "Restaurant", "UPI", LocalDate.of(2026, 12, 10));
        document.setId("txn1");
        Transaction saved = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("1500.00"), Currency.INR, "cat1",
                "Restaurant", "UPI", LocalDate.of(2026, 12, 10));
        saved.setId("txn1");

        when(transactionMapper.toDocument(request, userId)).thenReturn(document);
        when(transactionRepository.save(document)).thenReturn(saved);
        when(transactionMapper.toResponse(saved)).thenReturn(
                new TransactionResponse("txn1", userId, TransactionType.EXPENSE,
                        new BigDecimal("1500.00"), Currency.INR, "cat1",
                        "Restaurant", "UPI", LocalDate.of(2026, 12, 10),
                        null, null)
        );

        TransactionResponse response = transactionService.createTransaction(request, userId);

        assertNotNull(response);
        assertEquals("txn1", response.id());
        assertEquals(userId, response.userId());
        assertEquals(TransactionType.EXPENSE, response.type());
        assertEquals(new BigDecimal("1500.00"), response.amount());
        verify(transactionRepository).save(document);
    }

    @Test
    void getTransaction_shouldReturnTransactionWhenOwner() {
        String userId = "user1";
        String txnId = "txn1";
        Transaction document = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("1500.00"), Currency.INR, "cat1",
                "Restaurant", "UPI", LocalDate.of(2026, 12, 10));
        document.setId(txnId);

        when(transactionRepository.findByIdAndUserId(txnId, userId)).thenReturn(Optional.of(document));
        when(transactionMapper.toResponse(document)).thenReturn(
                new TransactionResponse(txnId, userId, TransactionType.EXPENSE,
                        new BigDecimal("1500.00"), Currency.INR, "cat1",
                        "Restaurant", "UPI", LocalDate.of(2026, 12, 10),
                        null, null)
        );

        Optional<TransactionResponse> result = transactionService.getTransaction(txnId, userId);

        assertTrue(result.isPresent());
        assertEquals(txnId, result.get().id());
        assertEquals(userId, result.get().userId());
    }

    @Test
    void getTransaction_shouldReturnEmptyWhenNotOwner() {
        String userId = "user1";
        String otherUserId = "user2";
        String txnId = "txn1";

        when(transactionRepository.findByIdAndUserId(txnId, userId)).thenReturn(Optional.empty());

        Optional<TransactionResponse> result = transactionService.getTransaction(txnId, userId);

        assertFalse(result.isPresent());
        verify(transactionRepository).findByIdAndUserId(txnId, userId);
    }

    @Test
    void getTransactions_shouldReturnPageForUser() {
        String userId = "user1";
        Pageable pageable = PageRequest.of(0, 20);
        Transaction document = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("1500.00"), Currency.INR, "cat1",
                "Restaurant", "UPI", LocalDate.of(2026, 12, 10));
        document.setId("txn1");
        Page<Transaction> page = new PageImpl<>(List.of(document), pageable, 1);

        when(transactionRepository.findByUserId(userId, pageable)).thenReturn(page);
        when(transactionMapper.toResponse(document)).thenReturn(
                new TransactionResponse("txn1", userId, TransactionType.EXPENSE,
                        new BigDecimal("1500.00"), Currency.INR, "cat1",
                        "Restaurant", "UPI", LocalDate.of(2026, 12, 10),
                        null, null)
        );

        Page<TransactionResponse> result = transactionService.getTransactions(userId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        verify(transactionRepository).findByUserId(userId, pageable);
    }

    @Test
    void getTransactionsByType_shouldReturnFilteredPage() {
        String userId = "user1";
        TransactionType type = TransactionType.INCOME;
        Pageable pageable = PageRequest.of(0, 20);
        Transaction document = new Transaction(userId, type,
                new BigDecimal("75000.00"), Currency.INR, "cat1",
                "Salary", "Bank Transfer", LocalDate.of(2026, 12, 1));
        document.setId("txn1");
        Page<Transaction> page = new PageImpl<>(List.of(document), pageable, 1);

        when(transactionRepository.findByUserIdAndType(userId, type, pageable)).thenReturn(page);
        when(transactionMapper.toResponse(document)).thenReturn(
                new TransactionResponse("txn1", userId, type,
                        new BigDecimal("75000.00"), Currency.INR, "cat1",
                        "Salary", "Bank Transfer", LocalDate.of(2026, 12, 1),
                        null, null)
        );

        Page<TransactionResponse> result = transactionService.getTransactionsByType(userId, type, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(transactionRepository).findByUserIdAndType(userId, type, pageable);
    }

    @Test
    void updateTransaction_shouldUpdateAndReturnResponse() {
        String userId = "user1";
        String txnId = "txn1";
        Transaction existing = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("1500.00"), Currency.INR, "cat1",
                "Restaurant", "UPI", LocalDate.of(2026, 12, 10));
        existing.setId(txnId);

        TransactionUpdateRequest request = new TransactionUpdateRequest(
                TransactionType.INCOME,
                new BigDecimal("2000.00"),
                "USD",
                "cat2",
                "Freelancing",
                "PayPal",
                LocalDate.of(2026, 12, 11)
        );
        Transaction updated = new Transaction(userId, TransactionType.INCOME,
                new BigDecimal("2000.00"), Currency.USD, "cat2",
                "Freelancing", "PayPal", LocalDate.of(2026, 12, 11));
        updated.setId(txnId);

        when(transactionRepository.findByIdAndUserId(txnId, userId)).thenReturn(Optional.of(existing));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(updated);
        when(transactionMapper.toResponse(updated)).thenReturn(
                new TransactionResponse(txnId, userId, TransactionType.INCOME,
                        new BigDecimal("2000.00"), Currency.USD, "cat2",
                        "Freelancing", "PayPal", LocalDate.of(2026, 12, 11),
                        null, null)
        );

        Optional<TransactionResponse> result = transactionService.updateTransaction(txnId, userId, request);

        assertTrue(result.isPresent());
        assertEquals(TransactionType.INCOME, result.get().type());
        assertEquals(new BigDecimal("2000.00"), result.get().amount());
        assertEquals(Currency.USD, result.get().currency());
    }

    @Test
    void updateTransaction_shouldReturnEmptyWhenNotOwner() {
        String userId = "user1";
        String txnId = "txn1";

        when(transactionRepository.findByIdAndUserId(txnId, userId)).thenReturn(Optional.empty());

        Optional<TransactionResponse> result = transactionService.updateTransaction(txnId, userId, null);

        assertFalse(result.isPresent());
    }

    @Test
    void deleteTransaction_shouldReturnTrueWhenDeleted() {
        String userId = "user1";
        String txnId = "txn1";

        when(transactionRepository.existsByIdAndUserId(txnId, userId)).thenReturn(true);

        boolean result = transactionService.deleteTransaction(txnId, userId);

        assertTrue(result);
        verify(transactionRepository).deleteByIdAndUserId(txnId, userId);
    }

    @Test
    void deleteTransaction_shouldReturnFalseWhenNotOwner() {
        String userId = "user1";
        String txnId = "txn1";

        when(transactionRepository.existsByIdAndUserId(txnId, userId)).thenReturn(false);

        boolean result = transactionService.deleteTransaction(txnId, userId);

        assertFalse(result);
        verify(transactionRepository, never()).deleteByIdAndUserId(anyString(), anyString());
    }

    @Test
    void transactionExists_shouldReturnTrueWhenExists() {
        String userId = "user1";
        String txnId = "txn1";

        when(transactionRepository.existsByIdAndUserId(txnId, userId)).thenReturn(true);

        assertTrue(transactionService.transactionExists(txnId, userId));
    }

    @Test
    void getTransactionsByDateRange_shouldReturnFilteredPage() {
        String userId = "user1";
        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = LocalDate.of(2026, 12, 31);
        Pageable pageable = PageRequest.of(0, 20);
        Transaction document = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("1500.00"), Currency.INR, "cat1",
                "Restaurant", "UPI", LocalDate.of(2026, 12, 15));
        document.setId("txn1");
        Page<Transaction> page = new PageImpl<>(List.of(document), pageable, 1);

        when(transactionRepository.findByUserIdAndTransactionDateBetween(userId, startDate, endDate, pageable)).thenReturn(page);
        when(transactionMapper.toResponse(document)).thenReturn(
                new TransactionResponse("txn1", userId, TransactionType.EXPENSE,
                        new BigDecimal("1500.00"), Currency.INR, "cat1",
                        "Restaurant", "UPI", LocalDate.of(2026, 12, 15),
                        null, null)
        );

        Page<TransactionResponse> result = transactionService.getTransactionsByDateRange(userId, startDate, endDate, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(transactionRepository).findByUserIdAndTransactionDateBetween(userId, startDate, endDate, pageable);
    }

    @Test
    void searchTransactions_shouldReturnFilteredResults() {
        String userId = "user1";
        String keyword = "restaurant";
        Pageable pageable = PageRequest.of(0, 20);
        Transaction document = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("1500.00"), Currency.INR, "cat1",
                "Restaurant Dinner", "UPI", LocalDate.of(2026, 12, 15));
        document.setId("txn1");
        Page<Transaction> page = new PageImpl<>(List.of(document), pageable, 1);

        when(transactionRepository.findByUserIdAndDescriptionContainingIgnoreCase(userId, keyword, pageable)).thenReturn(page);
        when(transactionMapper.toResponse(document)).thenReturn(
                new TransactionResponse("txn1", userId, TransactionType.EXPENSE,
                        new BigDecimal("1500.00"), Currency.INR, "cat1",
                        "Restaurant Dinner", "UPI", LocalDate.of(2026, 12, 15),
                        null, null)
        );

        Page<TransactionResponse> result = transactionService.searchTransactions(userId, keyword, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(transactionRepository).findByUserIdAndDescriptionContainingIgnoreCase(userId, keyword, pageable);
    }
}
