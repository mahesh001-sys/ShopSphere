
package com.shopsphere.category;

import com.shopsphere.common.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<ApiResponse<Category>> createCategory(
            @Valid @RequestBody Category category) {

        Category savedCategory = categoryService.createCategory(category);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Category created successfully!",
                        savedCategory
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Category>>> getAllCategories() {

        List<Category> categories = categoryService.getAllCategories();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Categories retrieved successfully!",
                        categories
                )
        );
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<Category>>> getActiveCategories() {

        List<Category> categories = categoryService.getActiveCategories();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Active categories retrieved successfully!",
                        categories
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> getCategoryById(
            @PathVariable Long id) {

        Category category = categoryService.getCategoryById(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Category retrieved successfully!",
                        category
                )
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Category>> getCategoryByName(
            @RequestParam String name) {

        Category category = categoryService.getCategoryByName(name);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Category retrieved successfully!",
                        category
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody Category category) {

        Category updatedCategory =
                categoryService.updateCategory(id, category);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Category updated successfully!",
                        updatedCategory
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @PathVariable Long id) {

        categoryService.deleteCategory(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Category deleted successfully!",
                        null
                )
        );
    }
}
