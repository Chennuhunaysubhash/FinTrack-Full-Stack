package com.fintrack.transaction.service;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.transaction.dto.TransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.dto.TransactionUpdateRequest;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.mapper.TransactionMapper;
import com.fintrack.transaction.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    public TransactionService(TransactionRepository transactionRepository,
                              TransactionMapper transactionMapper) {
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
    }

    public TransactionResponse createTransaction(TransactionRequest request, String userId) {
        Transaction transaction = transactionMapper.toDocument(request, userId);
        Transaction saved = transactionRepository.save(transaction);
        return transactionMapper.toResponse(saved);
    }

    public Optional<TransactionResponse> getTransaction(String id, String userId) {
        return transactionRepository.findByIdAndUserId(id, userId)
                .map(transactionMapper::toResponse);
    }

    public Page<TransactionResponse> getTransactions(String userId, Pageable pageable) {
        return transactionRepository.findByUserId(userId, pageable)
                .map(transactionMapper::toResponse);
    }

    public Page<TransactionResponse> getTransactionsByType(String userId, TransactionType type, Pageable pageable) {
        return transactionRepository.findByUserIdAndType(userId, type, pageable)
                .map(transactionMapper::toResponse);
    }

    public Page<TransactionResponse> getTransactionsByCategory(String userId, String categoryId, Pageable pageable) {
        return transactionRepository.findByUserIdAndCategoryId(userId, categoryId, pageable)
                .map(transactionMapper::toResponse);
    }

    public Page<TransactionResponse> getTransactionsByTypeAndCategory(String userId, TransactionType type,
                                                                       String categoryId, Pageable pageable) {
        return transactionRepository.findByUserIdAndTypeAndCategoryId(userId, type, categoryId, pageable)
                .map(transactionMapper::toResponse);
    }

    public Page<TransactionResponse> getTransactionsByTypeAndDateRange(String userId, TransactionType type,
                                                                        LocalDate startDate, LocalDate endDate,
                                                                        Pageable pageable) {
        return transactionRepository.findByUserIdAndTypeAndDateRange(userId, type, startDate, endDate, pageable)
                .map(transactionMapper::toResponse);
    }

    public Page<TransactionResponse> getTransactionsByDateRange(String userId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return transactionRepository.findByUserIdAndTransactionDateBetween(userId, startDate, endDate, pageable)
                .map(transactionMapper::toResponse);
    }

    public Page<TransactionResponse> searchTransactions(String userId, String keyword, Pageable pageable) {
        return transactionRepository.findByUserIdAndDescriptionContainingIgnoreCase(userId, keyword, pageable)
                .map(transactionMapper::toResponse);
    }

    public Optional<TransactionResponse> updateTransaction(String id, String userId, TransactionUpdateRequest request) {
        Optional<Transaction> existing = transactionRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Transaction transaction = existing.get();
        transactionMapper.updateDocumentFromRequest(transaction, request);
        Transaction saved = transactionRepository.save(transaction);
        return Optional.of(transactionMapper.toResponse(saved));
    }

    public boolean deleteTransaction(String id, String userId) {
        if (!transactionRepository.existsByIdAndUserId(id, userId)) {
            return false;
        }
        transactionRepository.deleteByIdAndUserId(id, userId);
        return true;
    }

    public boolean transactionExists(String id, String userId) {
        return transactionRepository.existsByIdAndUserId(id, userId);
    }
}
