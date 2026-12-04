package com.example.Library_Management_System.controller;

import com.example.Library_Management_System.dto.request.CategoryCreationRequest;
import com.example.Library_Management_System.dto.request.CategoryUpdationRequest;
import com.example.Library_Management_System.dto.response.ApiResponse;
import com.example.Library_Management_System.dto.response.CategoryResponse;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.service.CategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/categories")
@Tag(name = "Category", description = "Category Management APIs")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryController {

    CategoryService categoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @RequestBody @Valid CategoryCreationRequest request
    ) {
        log.info("Controller: Create Category");
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<CategoryResponse>builder()
                        .code(1000)
                        .result(categoryService.create(request))
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CategoryResponse>>> findAllCategories(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Controller: Find All Categories");
        return ResponseEntity.ok(
                ApiResponse.<PageResponse<CategoryResponse>>builder()
                        .code(1000)
                        .result(categoryService.getAll(page, size))
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> findCategoryById(@PathVariable("id") Long id) {
        log.info("Controller: Find Category By Id");
        return ResponseEntity.ok(
                ApiResponse.<CategoryResponse>builder()
                        .code(1000)
                        .result(categoryService.findById(id))
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable("id") Long id,
            @RequestBody @Valid CategoryUpdationRequest request
    ) {
        log.info("Controller: Update Category");
        return ResponseEntity.ok(
                ApiResponse.<CategoryResponse>builder()
                        .code(1000)
                        .result(categoryService.update(id, request))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable("id") Long id) {
        log.info("Controller: Delete Category");
        categoryService.delete(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("Category Deleted Successfully")
                        .build()
        );
    }
}