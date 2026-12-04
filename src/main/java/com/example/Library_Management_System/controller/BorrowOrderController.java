package com.example.Library_Management_System.controller;

import com.example.Library_Management_System.dto.request.BorrowOrderCreationRequest;
import com.example.Library_Management_System.dto.request.BorrowOrderDueDateUpdateRequest;
import com.example.Library_Management_System.dto.response.ApiResponse;
import com.example.Library_Management_System.dto.response.BorrowOrderResponse;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.enums.OrderStatus;
import com.example.Library_Management_System.dto.projection.BorrowOrderSummaryProjection;
import com.example.Library_Management_System.service.BorrowOrderService;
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
@RequestMapping("/borrow-orders")
@Tag(name = "BorrowOrder", description = "BorrowOrder Management APIs")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BorrowOrderController {

    BorrowOrderService borrowOrderService;

    // Độc giả đăng ký mượn sách
    @PostMapping
    public ResponseEntity<ApiResponse<BorrowOrderResponse>> createBorrowOrder(
            @RequestBody @Valid BorrowOrderCreationRequest request
    ) {
        log.info("Controller: Create Borrow Order");
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<BorrowOrderResponse>builder()
                        .code(1000)
                        .result(borrowOrderService.create(request))
                        .build()
        );
    }

    // Admin duyệt đơn mượn / duyệt trả / từ chối
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<BorrowOrderResponse>> updateStatus(
            @PathVariable("id") Long borrowOrderId,
            @RequestParam OrderStatus orderStatus
    ) {
        log.info("Controller: Update Borrow Order Status");
        BorrowOrderResponse result = borrowOrderService.updateStatus(borrowOrderId, orderStatus);
        return ResponseEntity.ok(
                ApiResponse.<BorrowOrderResponse>builder()
                        .code(1000)
                        .result(result)
                        .build()
        );
    }

    // Admin cập nhật gia hạn thêm thời gian trả sách
    @PatchMapping("/{id}/due-date")
    public ResponseEntity<ApiResponse<BorrowOrderResponse>> updateDueDate(
            @PathVariable("id") Long orderId,
            @RequestBody @Valid BorrowOrderDueDateUpdateRequest request
    ) {
        log.info("Controller: Admin update Due Date");
        return ResponseEntity.ok(
                ApiResponse.<BorrowOrderResponse>builder()
                        .code(1000)
                        .result(borrowOrderService.updateDueDate(orderId, request))
                        .build()
        );
    }

    // ADMIN Lấy danh sách tất cả đơn mượn
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BorrowOrderSummaryProjection>>> getAllBorrowOrdersSummary(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Controller: Get All Borrow Orders Summary");
        return ResponseEntity.ok(
                ApiResponse.<PageResponse<BorrowOrderSummaryProjection>>builder()
                        .code(1000)
                        .result(borrowOrderService.getAllOrdersSummary(status, page, size))
                        .build()
        );
    }

    // USER Xem lịch sử đơn mượn của chính mình
    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<PageResponse<BorrowOrderSummaryProjection>>> getMyBorrowOrdersSummary(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Controller: Get My Borrow Orders Summary");
        return ResponseEntity.ok(
                ApiResponse.<PageResponse<BorrowOrderSummaryProjection>>builder()
                        .code(1000)
                        .result(borrowOrderService.getMyOrdersSummary(status, page, size))
                        .build()
        );
    }
}