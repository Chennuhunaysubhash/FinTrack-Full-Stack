package com.fintrack.transaction.document;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.TransactionType;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Document(collection = "transactions")
@CompoundIndex(name = "idx_user_date", def = "{'userId': 1, 'transactionDate': -1}")
@CompoundIndex(name = "idx_user_type_date", def = "{'userId': 1, 'type': 1, 'transactionDate': -1}")
@CompoundIndex(name = "idx_user_category", def = "{'userId': 1, 'categoryId': 1}")
public class Transaction {

    @Id
    private String id;

    @Indexed
    private String userId;

    @Indexed
    private TransactionType type;

    private BigDecimal amount;

    private Currency currency;

    @Indexed
    private String categoryId;

    private String description;

    private String paymentMethod;

    private LocalDate transactionDate;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public Transaction() {
    }

    public Transaction(String userId, TransactionType type, BigDecimal amount, Currency currency,
                       String categoryId, String description, String paymentMethod, LocalDate transactionDate) {
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.categoryId = categoryId;
        this.description = description;
        this.paymentMethod = paymentMethod;
        this.transactionDate = transactionDate;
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

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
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

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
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
