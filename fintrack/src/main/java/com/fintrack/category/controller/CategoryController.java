package com.fintrack.category.controller;

import com.fintrack.category.dto.CategoryRequest;
import com.fintrack.category.dto.CategoryResponse;
import com.fintrack.category.dto.CategoryUpdateRequest;
import com.fintrack.category.service.CategoryService;
import com.fintrack.common.dto.ApiResponse;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.security.SecurityUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createCategory(@AuthenticationPrincipal SecurityUser securityUser,
                                                       @Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = categoryService.createCategory(request, securityUser.getId(), false);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getCategories(@AuthenticationPrincipal SecurityUser securityUser,
                                                      @PageableDefault(size = 20) Pageable pageable) {
        Page<CategoryResponse> categories = categoryService.getCategories(securityUser.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success("Categories retrieved", categories));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getCategory(@AuthenticationPrincipal SecurityUser securityUser,
                                                    @PathVariable String id) {
        return categoryService.getCategory(id, securityUser.getId())
                .map(category -> ResponseEntity.ok(ApiResponse.success("Category retrieved", category)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Category not found or access denied")));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateCategory(@AuthenticationPrincipal SecurityUser securityUser,
                                                       @PathVariable String id,
                                                       @Valid @RequestBody CategoryUpdateRequest request) {
        try {
            return categoryService.updateCategory(id, securityUser.getId(), request)
                    .map(category -> ResponseEntity.ok(ApiResponse.success("Category updated", category)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(ApiResponse.error("Category not found or access denied")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteCategory(@AuthenticationPrincipal SecurityUser securityUser,
                                                       @PathVariable String id) {
        try {
            boolean deleted = categoryService.deleteCategory(id, securityUser.getId());
            if (deleted) {
                return ResponseEntity.ok(ApiResponse.success("Category deleted successfully"));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Category not found or access denied"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/system")
    public ResponseEntity<ApiResponse> getSystemCategories(@PageableDefault(size = 20) Pageable pageable) {
        Page<CategoryResponse> categories = categoryService.getSystemCategories(pageable);
        return ResponseEntity.ok(ApiResponse.success("System categories retrieved", categories));
    }

    @GetMapping("/system/all")
    public ResponseEntity<ApiResponse> getAllSystemCategories() {
        List<CategoryResponse> categories = categoryService.getAllSystemCategoriesActive();
        return ResponseEntity.ok(ApiResponse.success("All system categories retrieved", categories));
    }

    @GetMapping("/user/all")
    public ResponseEntity<ApiResponse> getAllUserCategories(@AuthenticationPrincipal SecurityUser securityUser) {
        List<CategoryResponse> categories = categoryService.getAllUserCategoriesActive(securityUser.getId());
        return ResponseEntity.ok(ApiResponse.success("All user categories retrieved", categories));
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponse> filterCategories(@AuthenticationPrincipal SecurityUser securityUser,
                                                         @RequestParam(required = false) String type,
                                                         @RequestParam(required = false) String isSystem,
                                                         @PageableDefault(size = 20) Pageable pageable) {
        Page<CategoryResponse> results;

        try {
            if (type != null && isSystem != null) {
                boolean system = Boolean.parseBoolean(isSystem);
                TransactionType transactionType = TransactionType.valueOf(type.toUpperCase());

                if (system) {
                    results = categoryService.getSystemCategoriesByType(transactionType, pageable);
                } else {
                    results = categoryService.getUserCategoriesByType(securityUser.getId(), transactionType, pageable);
                }
            } else if (type != null) {
                results = categoryService.getCategoriesByType(securityUser.getId(),
                        TransactionType.valueOf(type.toUpperCase()), pageable);
            } else if (isSystem != null) {
                boolean system = Boolean.parseBoolean(isSystem);
                if (system) {
                    results = categoryService.getSystemCategories(pageable);
                } else {
                    results = categoryService.getUserCategories(securityUser.getId(), pageable);
                }
            } else {
                results = categoryService.getCategories(securityUser.getId(), pageable);
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid filter parameter: " + e.getMessage()));
        }

        return ResponseEntity.ok(ApiResponse.success("Filtered categories", results));
    }

    @PostMapping("/seed")
    public ResponseEntity<ApiResponse> seedSystemCategories() {
        categoryService.seedSystemCategories();
        return ResponseEntity.ok(ApiResponse.success("System categories seeded successfully"));
    }
}
