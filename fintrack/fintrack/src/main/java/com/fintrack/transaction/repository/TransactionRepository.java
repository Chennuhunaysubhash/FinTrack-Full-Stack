package com.fintrack.transaction.repository;

import com.fintrack.common.enums.TransactionType;
import com.fintrack.transaction.document.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends MongoRepository<Transaction, String> {

    Optional<Transaction> findByIdAndUserId(String id, String userId);

    Page<Transaction> findByUserId(String userId, Pageable pageable);

    Page<Transaction> findByUserIdAndType(String userId, TransactionType type, Pageable pageable);

    Page<Transaction> findByUserIdAndCategoryId(String userId, String categoryId, Pageable pageable);

    Page<Transaction> findByUserIdAndTypeAndCategoryId(String userId, TransactionType type, String categoryId, Pageable pageable);

    Page<Transaction> findByUserIdAndTransactionDateBetween(String userId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    Page<Transaction> findByUserIdAndDescriptionContainingIgnoreCase(String userId, String description, Pageable pageable);

    boolean existsByIdAndUserId(String id, String userId);

    void deleteByIdAndUserId(String id, String userId);

    @Query("{'userId': ?0, 'type': ?1, 'transactionDate': {$gte: ?2, $lte: ?3}}")
    Page<Transaction> findByUserIdAndTypeAndDateRange(String userId, TransactionType type, LocalDate startDate, LocalDate endDate, Pageable pageable);

    @Query("{'userId': ?0, 'transactionDate': {$gte: ?1, $lte: ?2}}")
    List<Transaction> findByUserIdAndDateRange(String userId, LocalDate startDate, LocalDate endDate);

    @Query("{'userId': ?0, 'type': 'EXPENSE', 'transactionDate': {$gte: ?1, $lte: ?2}}")
    List<Transaction> findByUserIdAndExpenseDateRange(String userId, LocalDate startDate, LocalDate endDate);

    @Query("{'userId': ?0, 'categoryId': ?1, 'type': 'EXPENSE', 'transactionDate': {$gte: ?2, $lt: ?3}}")
    List<Transaction> findByUserIdAndCategoryIdAndDateRange(String userId, String categoryId, LocalDate startDate, LocalDate endDate);
}
