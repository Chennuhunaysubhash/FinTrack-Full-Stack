package com.fintrack.category.mapper;

import com.fintrack.category.dto.CategoryRequest;
import com.fintrack.category.dto.CategoryResponse;
import com.fintrack.category.dto.CategoryUpdateRequest;
import com.fintrack.category.document.Category;
import com.fintrack.common.enums.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class CategoryMapperTest {

    private final CategoryMapper mapper = new CategoryMapper();

    @Test
    void toDocument_shouldMapRequestToDocument() {
        CategoryRequest request = new CategoryRequest(
                "EXPENSE",
                "Food",
                "Food and dining expenses"
        );
        String userId = "user1";

        Category document = mapper.toDocument(request, userId, false);

        assertEquals(userId, document.getUserId());
        assertEquals(TransactionType.EXPENSE, document.getType());
        assertEquals("Food", document.getName());
        assertEquals("Food and dining expenses", document.getDescription());
        assertFalse(document.isSystem());
        assertTrue(document.isActive());
        assertNotNull(document.getCreatedAt());
        assertNotNull(document.getUpdatedAt());
    }

    @Test
    void toDocument_shouldSetIsSystem() {
        CategoryRequest request = new CategoryRequest(
                "EXPENSE",
                "Food",
                "Food and dining expenses"
        );

        Category document = mapper.toDocument(request, "system", true);

        assertTrue(document.isSystem());
        assertEquals("system", document.getUserId());
    }

    @Test
    void toResponse_shouldMapDocumentToResponse() {
        Category document = new Category("user1", TransactionType.EXPENSE,
                "Food", "Food and dining expenses", false);
        document.setId("cat1");
        Instant now = Instant.now();
        document.setCreatedAt(now);
        document.setUpdatedAt(now);

        CategoryResponse response = mapper.toResponse(document);

        assertEquals("cat1", response.id());
        assertEquals("user1", response.userId());
        assertEquals(TransactionType.EXPENSE, response.type());
        assertEquals("Food", response.name());
        assertEquals("Food and dining expenses", response.description());
        assertFalse(response.isSystem());
        assertTrue(response.isActive());
        assertEquals(now, response.createdAt());
        assertEquals(now, response.updatedAt());
    }

    @Test
    void updateDocumentFromRequest_shouldUpdateAllFields() {
        Category category = new Category("user1", TransactionType.EXPENSE,
                "Food", "Food expenses", false);
        category.setId("cat1");

        CategoryUpdateRequest request = new CategoryUpdateRequest(
                "INCOME",
                "Salary",
                "Employment income"
        );

        mapper.updateDocumentFromRequest(category, request);

        assertEquals(TransactionType.INCOME, category.getType());
        assertEquals("Salary", category.getName());
        assertEquals("Employment income", category.getDescription());
        assertNotNull(category.getUpdatedAt());
    }

    @Test
    void updateDocumentFromRequest_shouldPreserveNullFields() {
        Category category = new Category("user1", TransactionType.EXPENSE,
                "Food", "Food expenses", false);
        category.setId("cat1");
        Instant originalUpdatedAt = category.getUpdatedAt();

        CategoryUpdateRequest request = new CategoryUpdateRequest(
                null,
                null,
                null
        );

        mapper.updateDocumentFromRequest(category, request);

        assertEquals(TransactionType.EXPENSE, category.getType());
        assertEquals("Food", category.getName());
        assertEquals("Food expenses", category.getDescription());
        assertTrue(category.getUpdatedAt().isAfter(originalUpdatedAt) ||
                category.getUpdatedAt().equals(originalUpdatedAt));
    }

    @Test
    void toDocument_withNullDescription_shouldMap() {
        CategoryRequest request = new CategoryRequest(
                "INCOME",
                "Salary",
                null
        );

        Category document = mapper.toDocument(request, "user1", false);

        assertNull(document.getDescription());
        assertEquals(TransactionType.INCOME, document.getType());
        assertEquals("Salary", document.getName());
    }

    @Test
    void toResponse_withNullFields_shouldMap() {
        Category document = new Category("user1", TransactionType.INCOME,
                "Salary", null, false);
        document.setId("cat1");

        CategoryResponse response = mapper.toResponse(document);

        assertEquals("cat1", response.id());
        assertNull(response.description());
    }

    @Test
    void categoryDocument_defaultValues_shouldBeSet() {
        Category category = new Category("user1", TransactionType.EXPENSE,
                "Food", "Food expenses", false);

        assertFalse(category.isSystem());
        assertTrue(category.isActive());
        assertNotNull(category.getCreatedAt());
        assertNotNull(category.getUpdatedAt());
    }
}
