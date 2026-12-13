package com.fintrack.recurring.document;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.Frequency;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Document(collection = "recurring_payments")
@CompoundIndex(name = "idx_user_status", def = "{'userId': 1, 'status': 1}")
@CompoundIndex(name = "idx_user_nextDate", def = "{'userId': 1, 'nextPaymentDate': 1}")
public class RecurringPayment {

    @Id
    private String id;

    @Indexed
    private String userId;

    @Indexed
    private String description;

    private BigDecimal amount;

    private Currency currency;

    @Indexed
    private Frequency frequency;

    @Indexed
    private LocalDate nextPaymentDate;

    @Indexed
    private String status;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public RecurringPayment() {
        this.status = "ACTIVE";
    }

    public RecurringPayment(String userId, String description, BigDecimal amount, Currency currency,
                            Frequency frequency, LocalDate nextPaymentDate, String status) {
        this.userId = userId;
        this.description = description;
        this.amount = amount;
        this.currency = currency;
        this.frequency = frequency;
        this.nextPaymentDate = nextPaymentDate;
        this.status = status;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public LocalDate getNextPaymentDate() {
        return nextPaymentDate;
    }

    public void setNextPaymentDate(LocalDate nextPaymentDate) {
        this.nextPaymentDate = nextPaymentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
