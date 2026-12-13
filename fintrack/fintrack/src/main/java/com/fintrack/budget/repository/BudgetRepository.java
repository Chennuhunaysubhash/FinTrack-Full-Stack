package com.fintrack.budget.repository;

import com.fintrack.budget.document.Budget;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface BudgetRepository extends MongoRepository<Budget, String> {

    Optional<Budget> findByIdAndUserId(String id, String userId);

    Page<Budget> findByUserId(String userId, Pageable pageable);

    Page<Budget> findByUserIdAndCategoryId(String userId, String categoryId, Pageable pageable);

    Page<Budget> findByUserIdAndPeriod(String userId, LocalDate period, Pageable pageable);

    boolean existsByIdAndUserId(String id, String userId);

    boolean existsByUserIdAndCategoryIdAndPeriod(String userId, String categoryId, LocalDate period);

    void deleteByIdAndUserId(String id, String userId);
}
