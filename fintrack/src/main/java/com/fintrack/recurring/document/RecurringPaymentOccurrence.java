package com.fintrack.recurring.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;

@Document(collection = "recurring_payment_occurrences")
@CompoundIndex(name = "idx_recurring_occurrence", def = "{'recurringPaymentId': 1, 'occurrenceDate': 1}", unique = true)
public class RecurringPaymentOccurrence {

    @Id
    private String id;

    @Indexed
    private String recurringPaymentId;

    @Indexed
    private LocalDate occurrenceDate;

    @Indexed
    private String transactionId;

    @CreatedDate
    private Instant processedAt;

    public RecurringPaymentOccurrence() {
    }

    public RecurringPaymentOccurrence(String recurringPaymentId, LocalDate occurrenceDate, String transactionId) {
        this.recurringPaymentId = recurringPaymentId;
        this.occurrenceDate = occurrenceDate;
        this.transactionId = transactionId;
        this.processedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRecurringPaymentId() {
        return recurringPaymentId;
    }

    public void setRecurringPaymentId(String recurringPaymentId) {
        this.recurringPaymentId = recurringPaymentId;
    }

    public LocalDate getOccurrenceDate() {
        return occurrenceDate;
    }

    public void setOccurrenceDate(LocalDate occurrenceDate) {
        this.occurrenceDate = occurrenceDate;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }
}
