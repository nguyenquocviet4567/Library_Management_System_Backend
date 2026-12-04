package com.example.Library_Management_System.controller;

import com.example.Library_Management_System.dto.request.BookCreationRequest;
import com.example.Library_Management_System.dto.request.BookUpdationRequest;
import com.example.Library_Management_System.dto.response.ApiResponse;
import com.example.Library_Management_System.dto.response.BookResponse;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.dto.projection.BookSummaryProjection;
import com.example.Library_Management_System.service.BookService;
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
@RequestMapping("/books")
@Tag(name = "Book", description = "Book Management APIs")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BookController {

    BookService bookService;

    @PostMapping
    ResponseEntity<ApiResponse<BookResponse>> createBook(@RequestBody @Valid BookCreationRequest request) {
        log.info("Controller: Create Book");
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<BookResponse>builder()
                        .code(1000)
                        .result(bookService.create(request))
                        .build()
        );
    }

    // Lấy danh sách Book có hỗ trợ phân trang, sắp xếp, lọc theo Category_Id, tìm theo Keyword
    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<BookSummaryProjection>>> getAllBooks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        log.info("Controller: Get All Books");
        return ResponseEntity.ok(
                ApiResponse.<PageResponse<BookSummaryProjection>>builder()
                        .code(1000)
                        .result(bookService.getAll(keyword, categoryId, page, size, sortBy, sortDir))
                        .build()
        );
    }

    @GetMapping("/{id}")
    ResponseEntity<ApiResponse<BookResponse>> getBookById(@PathVariable("id") Long id) {
        log.info("Controller: Get Book by ID");
        return ResponseEntity.ok(
                ApiResponse.<BookResponse>builder()
                        .code(1000)
                        .result(bookService.findById(id))
                        .build()
        );
    }

    @PutMapping("/{id}")
    ResponseEntity<ApiResponse<BookResponse>> updateBook(
            @PathVariable("id") Long id,
            @RequestBody @Valid BookUpdationRequest request
    ) {
        log.info("Controller: Update Book");
        return ResponseEntity.ok(
                ApiResponse.<BookResponse>builder()
                        .code(1000)
                        .result(bookService.update(id, request))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable("id") Long id) {
        log.info("Controller: Delete Book");
        bookService.delete(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("Book deleted")
                        .build()
        );
    }
}