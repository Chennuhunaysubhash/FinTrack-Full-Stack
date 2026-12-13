package com.fintrack.category.mapper;

import com.fintrack.category.document.Category;
import com.fintrack.category.dto.CategoryRequest;
import com.fintrack.category.dto.CategoryResponse;
import com.fintrack.category.dto.CategoryUpdateRequest;
import com.fintrack.common.enums.TransactionType;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toDocument(CategoryRequest request, String userId, boolean isSystem) {
        return new Category(
                userId,
                TransactionType.valueOf(request.type()),
                request.name(),
                request.description(),
                isSystem
        );
    }

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getUserId(),
                category.getType(),
                category.getName(),
                category.getDescription(),
                category.isSystem(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }

    public void updateDocumentFromRequest(Category category, CategoryUpdateRequest request) {
        if (request.type() != null) {
            category.setType(TransactionType.valueOf(request.type()));
        }
        if (request.name() != null) {
            category.setName(request.name());
        }
        if (request.description() != null) {
            category.setDescription(request.description());
        }
        category.setUpdatedAt(java.time.Instant.now());
    }
}
