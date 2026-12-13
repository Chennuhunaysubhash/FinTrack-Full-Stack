package com.fintrack.recurring.repository;

import com.fintrack.recurring.document.RecurringPaymentOccurrence;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface RecurringPaymentOccurrenceRepository extends MongoRepository<RecurringPaymentOccurrence, String> {

    Optional<RecurringPaymentOccurrence> findByRecurringPaymentIdAndOccurrenceDate(String recurringPaymentId, LocalDate occurrenceDate);

    boolean existsByRecurringPaymentIdAndOccurrenceDate(String recurringPaymentId, LocalDate occurrenceDate);
}
