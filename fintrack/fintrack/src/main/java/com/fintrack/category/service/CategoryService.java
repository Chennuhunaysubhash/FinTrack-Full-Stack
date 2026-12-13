package com.fintrack.category.service;

import com.fintrack.category.document.Category;
import com.fintrack.category.dto.CategoryRequest;
import com.fintrack.category.dto.CategoryResponse;
import com.fintrack.category.dto.CategoryUpdateRequest;
import com.fintrack.category.mapper.CategoryMapper;
import com.fintrack.category.repository.CategoryRepository;
import com.fintrack.common.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository,
                           CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    public CategoryResponse createCategory(CategoryRequest request, String userId, boolean isSystem) {
        if (categoryRepository.existsByNameAndUserIdAndType(
                request.name(), userId, TransactionType.valueOf(request.type()))) {
            throw new IllegalArgumentException(
                    "Category with name '" + request.name() + "' already exists for this type");
        }

        Category category = categoryMapper.toDocument(request, userId, isSystem);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

    public Optional<CategoryResponse> getCategory(String id, String userId) {
        return categoryRepository.findByIdAndUserId(id, userId)
                .map(categoryMapper::toResponse);
    }

    public Page<CategoryResponse> getCategories(String userId, Pageable pageable) {
        return categoryRepository.findByUserId(userId, pageable)
                .map(categoryMapper::toResponse);
    }

    public Page<CategoryResponse> getCategoriesByType(String userId, TransactionType type, Pageable pageable) {
        return categoryRepository.findByUserIdAndType(userId, type, pageable)
                .map(categoryMapper::toResponse);
    }

    public Page<CategoryResponse> getSystemCategories(Pageable pageable) {
        return categoryRepository.findByUserIdAndIsSystemTrue(pageable)
                .map(categoryMapper::toResponse);
    }

    public Page<CategoryResponse> getUserCategories(String userId, Pageable pageable) {
        return categoryRepository.findByUserIdAndIsSystemFalse(userId, pageable)
                .map(categoryMapper::toResponse);
    }

    public Page<CategoryResponse> getSystemCategoriesByType(TransactionType type, Pageable pageable) {
        return categoryRepository.findByUserIdAndTypeAndIsSystemTrue(null, type, pageable)
                .map(categoryMapper::toResponse);
    }

    public Page<CategoryResponse> getUserCategoriesByType(String userId, TransactionType type, Pageable pageable) {
        return categoryRepository.findByUserIdAndTypeAndIsSystemFalse(userId, type, pageable)
                .map(categoryMapper::toResponse);
    }

    public List<CategoryResponse> getAllSystemCategoriesActive() {
        return categoryRepository.findByUserIdAndIsSystemTrueAndIsActiveTrue("system")
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public List<CategoryResponse> getAllUserCategoriesActive(String userId) {
        return categoryRepository.findByUserIdAndIsSystemFalseAndIsActiveTrue(userId)
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public Optional<CategoryResponse> updateCategory(String id, String userId, CategoryUpdateRequest request) {
        Optional<Category> existing = categoryRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Category category = existing.get();

        if (category.isSystem() && !userId.equals("system")) {
            throw new IllegalArgumentException("System categories cannot be modified");
        }

        if (request.name() != null && !request.name().equals(category.getName())) {
            if (categoryRepository.existsByNameAndUserIdAndType(
                    request.name(), userId, category.getType())) {
                throw new IllegalArgumentException(
                        "Category with name '" + request.name() + "' already exists for this type");
            }
        }

        categoryMapper.updateDocumentFromRequest(category, request);
        Category saved = categoryRepository.save(category);
        return Optional.of(categoryMapper.toResponse(saved));
    }

    public boolean deleteCategory(String id, String userId) {
        Optional<Category> existing = categoryRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            return false;
        }

        Category category = existing.get();

        if (category.isSystem()) {
            throw new IllegalArgumentException("System categories cannot be deleted");
        }

        categoryRepository.deleteByIdAndUserId(id, userId);
        return true;
    }

    public boolean categoryExists(String id, String userId) {
        return categoryRepository.existsByIdAndUserId(id, userId);
    }

    public void seedSystemCategories() {
        List<Category> defaultExpenseCategories = List.of(
                new Category("system", TransactionType.EXPENSE, "Food", "Food and dining expenses", true),
                new Category("system", TransactionType.EXPENSE, "Transport", "Transportation and fuel", true),
                new Category("system", TransactionType.EXPENSE, "Shopping", "Retail and shopping", true),
                new Category("system", TransactionType.EXPENSE, "Rent", "Housing and rent", true),
                new Category("system", TransactionType.EXPENSE, "Healthcare", "Medical and health expenses", true),
                new Category("system", TransactionType.EXPENSE, "Education", "Education and courses", true),
                new Category("system", TransactionType.EXPENSE, "Entertainment", "Movies, games, and hobbies", true),
                new Category("system", TransactionType.EXPENSE, "Utilities", "Electricity, water, internet", true)
        );

        List<Category> defaultIncomeCategories = List.of(
                new Category("system", TransactionType.INCOME, "Salary", "Employment income", true),
                new Category("system", TransactionType.INCOME, "Freelancing", "Freelance and contract work", true),
                new Category("system", TransactionType.INCOME, "Business", "Business revenue", true),
                new Category("system", TransactionType.INCOME, "Investments", "Investment returns", true),
                new Category("system", TransactionType.INCOME, "Other Income", "Other sources of income", true)
        );

        for (Category category : defaultExpenseCategories) {
            if (!categoryRepository.existsByNameAndUserIdAndType(
                    category.getName(), "system", category.getType())) {
                categoryRepository.save(category);
            }
        }

        for (Category category : defaultIncomeCategories) {
            if (!categoryRepository.existsByNameAndUserIdAndType(
                    category.getName(), "system", category.getType())) {
                categoryRepository.save(category);
            }
        }
    }
}
