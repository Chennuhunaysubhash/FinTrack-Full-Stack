package com.fintrack.audit.repository;

import com.fintrack.audit.document.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface AuditLogRepository extends MongoRepository<AuditLog, String> {

    Page<AuditLog> findByUserId(String userId, Pageable pageable);

    Page<AuditLog> findByAction(String action, Pageable pageable);

    Page<AuditLog> findByResourceType(String resourceType, Pageable pageable);

    Page<AuditLog> findByTimestampBetween(Instant startTime, Instant endTime, Pageable pageable);

    Page<AuditLog> findBySuccess(boolean success, Pageable pageable);

    List<AuditLog> findByUserIdAndAction(String userId, String action);
}
