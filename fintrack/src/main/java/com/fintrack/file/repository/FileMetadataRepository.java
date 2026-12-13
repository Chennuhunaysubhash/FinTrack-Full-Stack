package com.fintrack.file.repository;

import com.fintrack.file.document.FileMetadata;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface FileMetadataRepository extends MongoRepository<FileMetadata, String> {

    Optional<FileMetadata> findByIdAndUserId(String id, String userId);

    Page<FileMetadata> findByUserId(String userId, Pageable pageable);

    Page<FileMetadata> findByUserIdAndTransactionId(String userId, String transactionId, Pageable pageable);

    List<FileMetadata> findByTransactionId(String transactionId);

    boolean existsByIdAndUserId(String id, String userId);

    void deleteByIdAndUserId(String id, String userId);
}
