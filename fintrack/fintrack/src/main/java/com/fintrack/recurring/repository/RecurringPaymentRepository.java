package com.fintrack.recurring.repository;

import com.fintrack.recurring.document.RecurringPayment;
import com.fintrack.recurring.document.RecurringPaymentOccurrence;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RecurringPaymentRepository extends MongoRepository<RecurringPayment, String> {

    Optional<RecurringPayment> findByIdAndUserId(String id, String userId);

    Page<RecurringPayment> findByUserId(String userId, Pageable pageable);

    Page<RecurringPayment> findByUserIdAndStatus(String userId, String status, Pageable pageable);

    Page<RecurringPayment> findByUserIdAndFrequency(String userId, com.fintrack.common.enums.Frequency frequency, Pageable pageable);

    List<RecurringPayment> findByStatusAndNextPaymentDateLessThanEqual(String status, LocalDate date);

    boolean existsByIdAndUserId(String id, String userId);

    void deleteByIdAndUserId(String id, String userId);
}
