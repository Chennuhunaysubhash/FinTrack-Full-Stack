package com.fintrack.category.document;

import com.fintrack.common.enums.TransactionType;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "categories")
@CompoundIndex(name = "idx_user_type", def = "{'userId': 1, 'type': 1}")
@CompoundIndex(name = "idx_type_isSystem", def = "{'type': 1, 'isSystem': 1}")
public class Category {

    @Id
    private String id;

    @Indexed
    private String userId;

    @Indexed
    private TransactionType type;

    @Indexed
    private String name;

    @Indexed
    private String description;

    @Indexed
    private boolean isSystem;

    @Indexed
    private boolean isActive;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public Category() {
        this.isSystem = false;
        this.isActive = true;
    }

    public Category(String userId, TransactionType type, String name, String description, boolean isSystem) {
        this.userId = userId;
        this.type = type;
        this.name = name;
        this.description = description;
        this.isSystem = isSystem;
        this.isActive = true;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isSystem() {
        return isSystem;
    }

    public void setSystem(boolean system) {
        isSystem = system;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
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
