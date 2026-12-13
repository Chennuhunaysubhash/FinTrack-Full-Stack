package com.fintrack.category.repository;

import com.fintrack.category.document.Category;
import com.fintrack.common.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends MongoRepository<Category, String> {

    Optional<Category> findByIdAndUserId(String id, String userId);

    Page<Category> findByUserId(String userId, Pageable pageable);

    Page<Category> findByUserIdAndType(String userId, TransactionType type, Pageable pageable);

    Page<Category> findByUserIdAndIsSystemTrue(Pageable pageable);

    Page<Category> findByUserIdAndIsSystemFalse(String userId, Pageable pageable);

    Page<Category> findByUserIdAndTypeAndIsSystemTrue(String userId, TransactionType type, Pageable pageable);

    Page<Category> findByUserIdAndTypeAndIsSystemFalse(String userId, TransactionType type, Pageable pageable);

    boolean existsByIdAndUserId(String id, String userId);

    boolean existsByNameAndUserIdAndType(String name, String userId, TransactionType type);

    void deleteByIdAndUserId(String id, String userId);

    List<Category> findByUserIdAndIsSystemTrueAndIsActiveTrue(String userId);

    List<Category> findByUserIdAndIsSystemFalseAndIsActiveTrue(String userId);
}
