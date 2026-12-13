package com.fintrack.category.service;

import com.fintrack.category.dto.CategoryRequest;
import com.fintrack.category.dto.CategoryResponse;
import com.fintrack.category.dto.CategoryUpdateRequest;
import com.fintrack.category.document.Category;
import com.fintrack.category.mapper.CategoryMapper;
import com.fintrack.category.repository.CategoryRepository;
import com.fintrack.common.enums.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest {

    private CategoryRepository categoryRepository;
    private CategoryMapper categoryMapper;
    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryRepository = mock(CategoryRepository.class);
        categoryMapper = mock(CategoryMapper.class);
        categoryService = new CategoryService(categoryRepository, categoryMapper);
    }

    @Test
    void createCategory_shouldCreateAndReturnResponse() {
        String userId = "user1";
        CategoryRequest request = new CategoryRequest(
                "EXPENSE",
                "Food",
                "Food and dining expenses"
        );
        Category document = new Category(userId, TransactionType.EXPENSE,
                "Food", "Food and dining expenses", false);
        document.setId("cat1");
        Category saved = new Category(userId, TransactionType.EXPENSE,
                "Food", "Food and dining expenses", false);
        saved.setId("cat1");

        when(categoryRepository.existsByNameAndUserIdAndType(
                "Food", userId, TransactionType.EXPENSE)).thenReturn(false);
        when(categoryMapper.toDocument(request, userId, false)).thenReturn(document);
        when(categoryRepository.save(document)).thenReturn(saved);
        when(categoryMapper.toResponse(saved)).thenReturn(
                new CategoryResponse("cat1", userId, TransactionType.EXPENSE,
                        "Food", "Food and dining expenses", false, true,
                        Instant.now(), Instant.now())
        );

        CategoryResponse response = categoryService.createCategory(request, userId, false);

        assertNotNull(response);
        assertEquals("cat1", response.id());
        assertEquals(userId, response.userId());
        assertEquals(TransactionType.EXPENSE, response.type());
        assertEquals("Food", response.name());
        assertFalse(response.isSystem());
        assertTrue(response.isActive());
        verify(categoryRepository).save(document);
    }

    @Test
    void createCategory_shouldThrowWhenNameAlreadyExists() {
        String userId = "user1";
        CategoryRequest request = new CategoryRequest(
                "EXPENSE",
                "Food",
                "Food and dining expenses"
        );

        when(categoryRepository.existsByNameAndUserIdAndType(
                "Food", userId, TransactionType.EXPENSE)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> categoryService.createCategory(request, userId, false));
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void getCategory_shouldReturnCategoryWhenOwner() {
        String userId = "user1";
        String catId = "cat1";
        Category document = new Category(userId, TransactionType.EXPENSE,
                "Food", "Food and dining expenses", false);
        document.setId(catId);

        when(categoryRepository.findByIdAndUserId(catId, userId)).thenReturn(Optional.of(document));
        when(categoryMapper.toResponse(document)).thenReturn(
                new CategoryResponse(catId, userId, TransactionType.EXPENSE,
                        "Food", "Food and dining expenses", false, true,
                        Instant.now(), Instant.now())
        );

        Optional<CategoryResponse> result = categoryService.getCategory(catId, userId);

        assertTrue(result.isPresent());
        assertEquals(catId, result.get().id());
        assertEquals(userId, result.get().userId());
    }

    @Test
    void getCategory_shouldReturnEmptyWhenNotOwner() {
        String userId = "user1";
        String catId = "cat1";

        when(categoryRepository.findByIdAndUserId(catId, userId)).thenReturn(Optional.empty());

        Optional<CategoryResponse> result = categoryService.getCategory(catId, userId);

        assertFalse(result.isPresent());
        verify(categoryRepository).findByIdAndUserId(catId, userId);
    }

    @Test
    void getCategories_shouldReturnPageForUser() {
        String userId = "user1";
        Pageable pageable = PageRequest.of(0, 20);
        Category document = new Category(userId, TransactionType.EXPENSE,
                "Food", "Food and dining expenses", false);
        document.setId("cat1");
        Page<Category> page = new PageImpl<>(List.of(document), pageable, 1);

        when(categoryRepository.findByUserId(userId, pageable)).thenReturn(page);
        when(categoryMapper.toResponse(document)).thenReturn(
                new CategoryResponse("cat1", userId, TransactionType.EXPENSE,
                        "Food", "Food and dining expenses", false, true,
                        Instant.now(), Instant.now())
        );

        Page<CategoryResponse> result = categoryService.getCategories(userId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        verify(categoryRepository).findByUserId(userId, pageable);
    }

    @Test
    void getCategoriesByType_shouldReturnFilteredPage() {
        String userId = "user1";
        TransactionType type = TransactionType.INCOME;
        Pageable pageable = PageRequest.of(0, 20);
        Category document = new Category(userId, type,
                "Salary", "Employment income", false);
        document.setId("cat1");
        Page<Category> page = new PageImpl<>(List.of(document), pageable, 1);

        when(categoryRepository.findByUserIdAndType(userId, type, pageable)).thenReturn(page);
        when(categoryMapper.toResponse(document)).thenReturn(
                new CategoryResponse("cat1", userId, type,
                        "Salary", "Employment income", false, true,
                        Instant.now(), Instant.now())
        );

        Page<CategoryResponse> result = categoryService.getCategoriesByType(userId, type, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(categoryRepository).findByUserIdAndType(userId, type, pageable);
    }

    @Test
    void getSystemCategories_shouldReturnSystemPage() {
        Pageable pageable = PageRequest.of(0, 20);
        Category document = new Category("system", TransactionType.EXPENSE,
                "Food", "Food and dining expenses", true);
        document.setId("cat1");
        Page<Category> page = new PageImpl<>(List.of(document), pageable, 1);

        when(categoryRepository.findByUserIdAndIsSystemTrue(pageable)).thenReturn(page);
        when(categoryMapper.toResponse(document)).thenReturn(
                new CategoryResponse("cat1", "system", TransactionType.EXPENSE,
                        "Food", "Food and dining expenses", true, true,
                        Instant.now(), Instant.now())
        );

        Page<CategoryResponse> result = categoryService.getSystemCategories(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(categoryRepository).findByUserIdAndIsSystemTrue(pageable);
    }

    @Test
    void getUserCategories_shouldReturnUserPage() {
        String userId = "user1";
        Pageable pageable = PageRequest.of(0, 20);
        Category document = new Category(userId, TransactionType.EXPENSE,
                "Food", "Food and dining expenses", false);
        document.setId("cat1");
        Page<Category> page = new PageImpl<>(List.of(document), pageable, 1);

        when(categoryRepository.findByUserIdAndIsSystemFalse(userId, pageable)).thenReturn(page);
        when(categoryMapper.toResponse(document)).thenReturn(
                new CategoryResponse("cat1", userId, TransactionType.EXPENSE,
                        "Food", "Food and dining expenses", false, true,
                        Instant.now(), Instant.now())
        );

        Page<CategoryResponse> result = categoryService.getUserCategories(userId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(categoryRepository).findByUserIdAndIsSystemFalse(userId, pageable);
    }

    @Test
    void updateCategory_shouldUpdateAndReturnResponse() {
        String userId = "user1";
        String catId = "cat1";
        Category existing = new Category(userId, TransactionType.EXPENSE,
                "Food", "Food and dining expenses", false);
        existing.setId(catId);

        CategoryUpdateRequest request = new CategoryUpdateRequest(
                "EXPENSE",
                "Groceries",
                "Grocery and food expenses"
        );
        Category updated = new Category(userId, TransactionType.EXPENSE,
                "Groceries", "Grocery and food expenses", false);
        updated.setId(catId);

        when(categoryRepository.findByIdAndUserId(catId, userId)).thenReturn(Optional.of(existing));
        when(categoryRepository.existsByNameAndUserIdAndType(
                "Groceries", userId, TransactionType.EXPENSE)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(updated);
        when(categoryMapper.toResponse(updated)).thenReturn(
                new CategoryResponse(catId, userId, TransactionType.EXPENSE,
                        "Groceries", "Grocery and food expenses", false, true,
                        Instant.now(), Instant.now())
        );

        Optional<CategoryResponse> result = categoryService.updateCategory(catId, userId, request);

        assertTrue(result.isPresent());
        assertEquals("Groceries", result.get().name());
        assertEquals("Grocery and food expenses", result.get().description());
    }

    @Test
    void updateCategory_shouldReturnEmptyWhenNotOwner() {
        String userId = "user1";
        String catId = "cat1";

        when(categoryRepository.findByIdAndUserId(catId, userId)).thenReturn(Optional.empty());

        Optional<CategoryResponse> result = categoryService.updateCategory(catId, userId, null);

        assertFalse(result.isPresent());
    }

    @Test
    void updateCategory_shouldThrowWhenSystemCategoryModifiedByUser() {
        String userId = "user1";
        String catId = "cat1";
        Category systemCategory = new Category("system", TransactionType.EXPENSE,
                "Food", "Food and dining expenses", true);
        systemCategory.setId(catId);

        CategoryUpdateRequest request = new CategoryUpdateRequest(
                "EXPENSE",
                "Renamed Food",
                "Updated description"
        );

        when(categoryRepository.findByIdAndUserId(catId, userId)).thenReturn(Optional.of(systemCategory));

        assertThrows(IllegalArgumentException.class,
                () -> categoryService.updateCategory(catId, userId, request));
    }

    @Test
    void deleteCategory_shouldReturnTrueWhenDeleted() {
        String userId = "user1";
        String catId = "cat1";
        Category category = new Category(userId, TransactionType.EXPENSE,
                "Food", "Food and dining expenses", false);
        category.setId(catId);

        when(categoryRepository.findByIdAndUserId(catId, userId)).thenReturn(Optional.of(category));

        boolean result = categoryService.deleteCategory(catId, userId);

        assertTrue(result);
        verify(categoryRepository).deleteByIdAndUserId(catId, userId);
    }

    @Test
    void deleteCategory_shouldReturnFalseWhenNotOwner() {
        String userId = "user1";
        String catId = "cat1";

        when(categoryRepository.existsByIdAndUserId(catId, userId)).thenReturn(false);

        boolean result = categoryService.deleteCategory(catId, userId);

        assertFalse(result);
        verify(categoryRepository, never()).deleteByIdAndUserId(anyString(), anyString());
    }

    @Test
    void deleteCategory_shouldThrowWhenSystemCategory() {
        String userId = "user1";
        String catId = "cat1";
        Category systemCategory = new Category("system", TransactionType.EXPENSE,
                "Food", "Food and dining expenses", true);
        systemCategory.setId(catId);

        when(categoryRepository.findByIdAndUserId(catId, userId)).thenReturn(Optional.of(systemCategory));

        assertThrows(IllegalArgumentException.class,
                () -> categoryService.deleteCategory(catId, userId));
    }

    @Test
    void categoryExists_shouldReturnTrueWhenExists() {
        String userId = "user1";
        String catId = "cat1";

        when(categoryRepository.existsByIdAndUserId(catId, userId)).thenReturn(true);

        assertTrue(categoryService.categoryExists(catId, userId));
    }

    @Test
    void getAllSystemCategoriesActive_shouldReturnActiveSystemCategories() {
        Category document = new Category("system", TransactionType.EXPENSE,
                "Food", "Food and dining expenses", true);
        document.setId("cat1");

        when(categoryRepository.findByUserIdAndIsSystemTrueAndIsActiveTrue(null))
                .thenReturn(List.of(document));
        when(categoryMapper.toResponse(document)).thenReturn(
                new CategoryResponse("cat1", "system", TransactionType.EXPENSE,
                        "Food", "Food and dining expenses", true, true,
                        Instant.now(), Instant.now())
        );

        List<CategoryResponse> result = categoryService.getAllSystemCategoriesActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(categoryRepository).findByUserIdAndIsSystemTrueAndIsActiveTrue(null);
    }

    @Test
    void getAllUserCategoriesActive_shouldReturnActiveUserCategories() {
        String userId = "user1";
        Category document = new Category(userId, TransactionType.EXPENSE,
                "Food", "Food and dining expenses", false);
        document.setId("cat1");

        when(categoryRepository.findByUserIdAndIsSystemFalseAndIsActiveTrue(userId))
                .thenReturn(List.of(document));
        when(categoryMapper.toResponse(document)).thenReturn(
                new CategoryResponse("cat1", userId, TransactionType.EXPENSE,
                        "Food", "Food and dining expenses", false, true,
                        Instant.now(), Instant.now())
        );

        List<CategoryResponse> result = categoryService.getAllUserCategoriesActive(userId);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(categoryRepository).findByUserIdAndIsSystemFalseAndIsActiveTrue(userId);
    }

    @Test
    void seedSystemCategories_shouldSeedDefaults() {
        when(categoryRepository.existsByNameAndUserIdAndType(
                "Food", "system", TransactionType.EXPENSE)).thenReturn(false);
        when(categoryRepository.existsByNameAndUserIdAndType(
                "Transport", "system", TransactionType.EXPENSE)).thenReturn(false);
        when(categoryRepository.existsByNameAndUserIdAndType(
                "Salary", "system", TransactionType.INCOME)).thenReturn(false);
        when(categoryRepository.existsByNameAndUserIdAndType(
                "Freelancing", "system", TransactionType.INCOME)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        categoryService.seedSystemCategories();

        verify(categoryRepository, times(13)).save(any(Category.class));
    }

    @Test
    void seedSystemCategories_shouldNotDuplicateExisting() {
        when(categoryRepository.existsByNameAndUserIdAndType(
                "Food", "system", TransactionType.EXPENSE)).thenReturn(true);
        when(categoryRepository.existsByNameAndUserIdAndType(
                "Salary", "system", TransactionType.INCOME)).thenReturn(true);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        categoryService.seedSystemCategories();

        verify(categoryRepository, times(11)).save(any(Category.class));
    }

    @Test
    void categoryRequest_withValidData_shouldPass() {
        CategoryRequest request = new CategoryRequest(
                "EXPENSE",
                "Food",
                "Food and dining expenses"
        );
        assertEquals(TransactionType.EXPENSE, TransactionType.valueOf(request.type()));
        assertEquals("Food", request.name());
        assertEquals("Food and dining expenses", request.description());
    }

    @Test
    void categoryUpdateRequest_withValidData_shouldPass() {
        CategoryUpdateRequest request = new CategoryUpdateRequest(
                "INCOME",
                "Salary",
                "Employment income"
        );
        assertEquals(TransactionType.INCOME, TransactionType.valueOf(request.type()));
        assertEquals("Salary", request.name());
        assertEquals("Employment income", request.description());
    }
}
