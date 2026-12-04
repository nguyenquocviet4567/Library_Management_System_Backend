//package com.example.Library_Management_System.service;
//
//import com.example.Library_Management_System.domain.entity.Book;
//import com.example.Library_Management_System.domain.entity.BorrowOrder;
//import com.example.Library_Management_System.domain.entity.BorrowOrderDetail;
//import com.example.Library_Management_System.domain.entity.User;
//import com.example.Library_Management_System.dto.projection.BorrowOrderSummaryProjection;
//import com.example.Library_Management_System.dto.request.BorrowOrderCreationRequest;
//import com.example.Library_Management_System.dto.request.BorrowOrderDetailRequest;
//import com.example.Library_Management_System.dto.request.BorrowOrderDueDateUpdateRequest;
//import com.example.Library_Management_System.dto.response.BorrowOrderResponse;
//import com.example.Library_Management_System.dto.response.PageResponse;
//import com.example.Library_Management_System.enums.OrderStatus;
//import com.example.Library_Management_System.exception.AppException;
//import com.example.Library_Management_System.exception.ErrorCode;
//import com.example.Library_Management_System.mapper.BorrowOrderMapper;
//import com.example.Library_Management_System.repository.BookRepository;
//import com.example.Library_Management_System.repository.BorrowOrderDetailRepository;
//import com.example.Library_Management_System.repository.BorrowOrderRepository;
//import com.example.Library_Management_System.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import java.time.LocalDate;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//import java.util.function.Function;
//import java.util.stream.Collectors;
//
//@Service
//@Slf4j
//@RequiredArgsConstructor
//public class BorrowOrderService {
//
//    private final BorrowOrderRepository borrowOrderRepository;
//    private final BorrowOrderDetailRepository borrowOrderDetailRepository;
//    private final UserRepository userRepository;
//    private final BookRepository bookRepository;
//    private final BorrowOrderMapper borrowOrderMapper;
//
//    // User tạo yêu cầu mượn sách
//    @Transactional
//    public BorrowOrderResponse create(BorrowOrderCreationRequest request) {
//        String username = SecurityContextHolder.getContext().getAuthentication().getName();
//        log.info("Service: Create borrow order for username={}", username);
//
//        User user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
//
//        // 1. Tạo và lưu đơn mượn cha trước để sinh ra Order ID
//        BorrowOrder order = BorrowOrder.builder()
//                .userId(user.getId())
//                .borrowDate(LocalDate.now())
//                .dueDate(request.getDueDate())
//                .status(OrderStatus.PENDING)
//                .build();
//
//        BorrowOrder savedOrder = borrowOrderRepository.save(order);
//
//        Set<Long> bookIds = request.getItems().stream().map(BorrowOrderDetailRequest::getBookId).collect(Collectors.toSet());
//
//        List<Book> books = bookRepository.findAllById(bookIds);
//
//        if(books.size() != bookIds.size()){
//            throw new AppException(ErrorCode.BOOK_NOT_EXISTED);
//        }
//
//        // Tạo Map tra cứu Book theo Id
//        Map<Long, Book> bookMap = books.stream().collect(Collectors.toMap(Book::getId, Function.identity()));
//
//        // 2. Kiểm tra tồn kho và tạo danh sách chi tiết đơn mượn
//        List<BorrowOrderDetail> details = new ArrayList<>();
//
//        for (BorrowOrderDetailRequest item : request.getItems()) {
//            Book book = bookMap.get(item.getBookId());
//
//            if (book.getQuantity() < item.getQuantity()) {
//                throw new AppException(ErrorCode.BOOK_OUT_OF_STOCK);
//            }
//
//            BorrowOrderDetail orderDetail = BorrowOrderDetail.builder()
//                    .orderId(savedOrder.getId())
//                    .bookId(book.getId())
//                    .quantity(item.getQuantity())
//                    .build();
//
//            details.add(orderDetail);
//        }
//
//        // 3. Lưu toàn bộ danh sách order details
//        borrowOrderDetailRepository.saveAll(details);
//
//        return borrowOrderMapper.toBorrowOrderResponse(savedOrder);
//    }
//
//    // [Admin] Cập nhật trạng thái đơn (PENDING -> APPROVED / REJECTED, APPROVED -> RETURNED)
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional
//    public BorrowOrderResponse updateStatus(Long borrowOrderId, OrderStatus newStatus) {
//        log.info("Service: Admin update borrow order status id={}, newStatus={}", borrowOrderId, newStatus);
//
//        BorrowOrder borrowOrder = borrowOrderRepository.findById(borrowOrderId)
//                .orElseThrow(() -> new AppException(ErrorCode.BORROW_ORDER_NOT_EXISTED));
//
//        OrderStatus currentStatus = borrowOrder.getStatus();
//        if (currentStatus == newStatus) {
//            return borrowOrderMapper.toBorrowOrderResponse(borrowOrder);
//        }
//
//        // Luồng Admin duyệt mượn/trả sách & Cập nhật tồn kho tự động
//        if (newStatus == OrderStatus.APPROVED && currentStatus == OrderStatus.PENDING) {
//            adjustStockForOrder(borrowOrderId, true);
//        } else if (newStatus == OrderStatus.RETURNED && currentStatus == OrderStatus.APPROVED) {
//            borrowOrder.setReturnDate(LocalDate.now());
//            adjustStockForOrder(borrowOrderId, false);
//        } else if (newStatus == OrderStatus.REJECTED && currentStatus == OrderStatus.PENDING) {
//            log.info("Service: Borrow order id={} rejected from PENDING state", borrowOrderId);
//        } else {
//            throw new AppException(ErrorCode.INVALID_ORDER_STATUS_TRANSITION);
//        }
//
//        borrowOrder.setStatus(newStatus);
//        return borrowOrderMapper.toBorrowOrderResponse(borrowOrderRepository.save(borrowOrder));
//    }
//
//    private void adjustStockForOrder(Long borrowOrderId, boolean isDeduct) {
//        List<BorrowOrderDetail> details = borrowOrderDetailRepository.findAllByOrderId(borrowOrderId);
//
//        for (BorrowOrderDetail detail : details) {
//            Long bookId = detail.getBookId();
//            int qty = detail.getQuantity();
//
//            if (isDeduct) {
//                if (bookRepository.deductStock(bookId, qty) == 0) {
//                    throw new AppException(ErrorCode.BOOK_OUT_OF_STOCK);
//                }
//            } else {
//                bookRepository.addStock(bookId, qty);
//            }
//        }
//    }
//
//    // Admin cập nhật gia hạn thêm thời gian trả sách
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional
//    public BorrowOrderResponse updateDueDate(Long borrowOrderId, BorrowOrderDueDateUpdateRequest request) {
//        log.info("Service: Admin update due date for borrow order id={}, newDueDate={}", borrowOrderId, request.getDueDate());
//
//        BorrowOrder borrowOrder = borrowOrderRepository.findById(borrowOrderId)
//                .orElseThrow(() -> new AppException(ErrorCode.BORROW_ORDER_NOT_EXISTED));
//
//        if (borrowOrder.getStatus() == OrderStatus.REJECTED || borrowOrder.getStatus() == OrderStatus.RETURNED) {
//            throw new AppException(ErrorCode.CANNOT_UPDATE_DUE_DATE);
//        }
//
//        borrowOrder.setDueDate(request.getDueDate());
//        return borrowOrderMapper.toBorrowOrderResponse(borrowOrderRepository.save(borrowOrder));
//    }
//
//    // ADMIN Lấy tất cả danh sách đơn mượn (Có Phân trang & Tối ưu bằng Projection)
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional(readOnly = true)
//    public PageResponse<BorrowOrderSummaryProjection> getAllOrdersSummary(OrderStatus status, int page, int size) {
//        log.info("Service: Admin get all borrow orders summary status={}, page={}, size={}", status, page, size);
//
//        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").descending());
//        Page<BorrowOrderSummaryProjection> pageData = borrowOrderRepository.findAllOrdersSummary(null, status, pageable);
//
//        return PageResponse.<BorrowOrderSummaryProjection>builder()
//                .items(pageData.getContent())
//                .page(page)
//                .size(size)
//                .totalElements(pageData.getTotalElements())
//                .totalPages(pageData.getTotalPages())
//                .build();
//    }
//
//    @PreAuthorize("hasRole('USER')")
//    @Transactional(readOnly = true)
//    public PageResponse<BorrowOrderSummaryProjection> getMyOrdersSummary(OrderStatus status, int page, int size) {
//        String username = SecurityContextHolder.getContext().getAuthentication().getName();
//        log.info("Service: Get my borrow orders summary for username={}, status={}, page={}, size={}", username, status, page, size);
//
//        User user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
//
//        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").descending());
//        Page<BorrowOrderSummaryProjection> pageData = borrowOrderRepository.findAllOrdersSummary(user.getId(), status, pageable);
//
//        return PageResponse.<BorrowOrderSummaryProjection>builder()
//                .items(pageData.getContent())
//                .page(page)
//                .size(size)
//                .totalElements(pageData.getTotalElements())
//                .totalPages(pageData.getTotalPages())
//                .build();
//    }
//}




package com.example.Library_Management_System.service;

import com.example.Library_Management_System.domain.entity.Book;
import com.example.Library_Management_System.domain.entity.BorrowOrder;
import com.example.Library_Management_System.domain.entity.BorrowOrderDetail;
import com.example.Library_Management_System.domain.entity.User;
import com.example.Library_Management_System.dto.projection.BorrowOrderSummaryProjection;
import com.example.Library_Management_System.dto.request.BorrowOrderCreationRequest;
import com.example.Library_Management_System.dto.request.BorrowOrderDetailRequest;
import com.example.Library_Management_System.dto.request.BorrowOrderDueDateUpdateRequest;
import com.example.Library_Management_System.dto.response.BorrowOrderDetailResponse;
import com.example.Library_Management_System.dto.response.BorrowOrderResponse;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.enums.OrderStatus;
import com.example.Library_Management_System.exception.AppException;
import com.example.Library_Management_System.exception.ErrorCode;
import com.example.Library_Management_System.mapper.BorrowOrderMapper;
import com.example.Library_Management_System.repository.BookRepository;
import com.example.Library_Management_System.repository.BorrowOrderDetailRepository;
import com.example.Library_Management_System.repository.BorrowOrderRepository;
import com.example.Library_Management_System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class BorrowOrderService {

    private static final int MAX_PAGE_SIZE = 100;

    private final BorrowOrderRepository borrowOrderRepository;
    private final BorrowOrderDetailRepository borrowOrderDetailRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BorrowOrderMapper borrowOrderMapper;

    // User tạo yêu cầu mượn sách
    // (items, dueDate, quantity được kiểm tra bằng @Valid ở DTO nên ở đây không bị null/rỗng)
    @Transactional
    @PreAuthorize("hasRole('USER')")
    public BorrowOrderResponse create(BorrowOrderCreationRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Service: Create borrow order for username={}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // 1. Kiểm tra danh sách sách TRƯỚC khi lưu bất cứ thứ gì
        Set<Long> bookIds = request.getItems().stream()
                .map(BorrowOrderDetailRequest::getBookId)
                .collect(Collectors.toSet());

        // Cùng một bookId xuất hiện nhiều lần thì tổng số lượng có thể vượt kho mà vẫn lọt kiểm tra
        if (bookIds.size() != request.getItems().size()) {
            throw new AppException(ErrorCode.DUPLICATE_BOOK_IN_ORDER);
        }

        List<Book> books = bookRepository.findAllById(bookIds);

        if (books.size() != bookIds.size()) {
            throw new AppException(ErrorCode.BOOK_NOT_EXISTED);
        }

        // Tạo Map tra cứu Book theo Id
        Map<Long, Book> bookMap = books.stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));

        // 2. Kiểm tra tồn kho cho từng dòng
        for (BorrowOrderDetailRequest item : request.getItems()) {
            Book book = bookMap.get(item.getBookId());

            if (book.getQuantity() < item.getQuantity()) {
                throw new AppException(ErrorCode.BOOK_OUT_OF_STOCK);
            }
        }

        // 3. Tạo và lưu đơn mượn cha để sinh ra Order ID
        BorrowOrder order = BorrowOrder.builder()
                .userId(user.getId())
                .borrowDate(LocalDate.now())
                .dueDate(request.getDueDate())
                .status(OrderStatus.PENDING)
                .build();

        BorrowOrder savedOrder = borrowOrderRepository.save(order);

        // 4. Tạo và lưu toàn bộ chi tiết đơn mượn
        List<BorrowOrderDetail> details = request.getItems().stream().map(
                item -> BorrowOrderDetail.builder()
                        .orderId(savedOrder.getId())
                        .bookId(item.getBookId())
                        .quantity(item.getQuantity())
                        .build()
        ).toList();

        borrowOrderDetailRepository.saveAll(details);

        return mapToBorrowOrderResponse(savedOrder);
    }


    // [Admin] Cập nhật trạng thái đơn (PENDING -> APPROVED / REJECTED, APPROVED -> RETURNED)
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BorrowOrderResponse updateStatus(Long borrowOrderId, OrderStatus newStatus) {
        log.info("Service: Admin update borrow order status id={}, newStatus={}", borrowOrderId, newStatus);

        BorrowOrder borrowOrder = borrowOrderRepository.findById(borrowOrderId)
                .orElseThrow(() -> new AppException(ErrorCode.BORROW_ORDER_NOT_EXISTED));

        OrderStatus currentStatus = borrowOrder.getStatus();
        if (currentStatus == newStatus) {
            return borrowOrderMapper.toBorrowOrderResponse(borrowOrder);
        }

        // Luồng Admin duyệt mượn/trả sách & Cập nhật tồn kho tự động
        if (newStatus == OrderStatus.APPROVED && currentStatus == OrderStatus.PENDING) {
            adjustStockForOrder(borrowOrderId, true);
        } else if (newStatus == OrderStatus.RETURNED && currentStatus == OrderStatus.APPROVED) {
            borrowOrder.setReturnDate(LocalDate.now());
            adjustStockForOrder(borrowOrderId, false);
        } else if (newStatus == OrderStatus.REJECTED && currentStatus == OrderStatus.PENDING) {
            log.info("Service: Borrow order id={} rejected from PENDING state", borrowOrderId);
        } else {
            throw new AppException(ErrorCode.INVALID_ORDER_STATUS_TRANSITION);
        }

        borrowOrder.setStatus(newStatus);

       BorrowOrder savedOrder = borrowOrderRepository.save(borrowOrder);
        return mapToBorrowOrderResponse(savedOrder);
    }


    // isDeduct = true: trừ kho (khi duyệt); false: cộng kho (khi trả sách)
    // Nếu một cuốn hết hàng, exception làm rollback cả transaction nên các cuốn đã trừ trước đó được hoàn lại
    private void adjustStockForOrder(Long borrowOrderId, boolean isDeduct) {
        List<BorrowOrderDetail> details = borrowOrderDetailRepository.findAllByOrderId(borrowOrderId);

        for (BorrowOrderDetail detail : details) {
            Long bookId = detail.getBookId();
            int qty = detail.getQuantity();

            if (isDeduct) {
                if (bookRepository.deductStock(bookId, qty) == 0) {
                    throw new AppException(ErrorCode.BOOK_OUT_OF_STOCK);
                }
            } else {
                bookRepository.addStock(bookId, qty);
            }
        }
    }

    // Admin cập nhật gia hạn thêm thời gian trả sách
    // (dueDate được kiểm tra @NotNull @FutureOrPresent ở DTO)
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BorrowOrderResponse updateDueDate(Long borrowOrderId, BorrowOrderDueDateUpdateRequest request) {
        log.info("Service: Admin update due date for borrow order id={}, newDueDate={}", borrowOrderId, request.getDueDate());

        BorrowOrder borrowOrder = borrowOrderRepository.findById(borrowOrderId)
                .orElseThrow(() -> new AppException(ErrorCode.BORROW_ORDER_NOT_EXISTED));

        if (borrowOrder.getStatus() == OrderStatus.REJECTED || borrowOrder.getStatus() == OrderStatus.RETURNED) {
            throw new AppException(ErrorCode.CANNOT_UPDATE_DUE_DATE);
        }

        borrowOrder.setDueDate(request.getDueDate());
        BorrowOrder savedOrder = borrowOrderRepository.save(borrowOrder);
        return mapToBorrowOrderResponse(savedOrder);
    }

    // ADMIN Lấy tất cả danh sách đơn mượn (Có Phân trang & Tối ưu bằng Projection)
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public PageResponse<BorrowOrderSummaryProjection> getAllOrdersSummary(OrderStatus status, int page, int size) {
        log.info("Service: Admin get all borrow orders summary status={}, page={}, size={}", status, page, size);


        return getOrdersSummary(null, status, page, size);
    }

    @PreAuthorize("hasRole('USER')")
    @Transactional(readOnly = true)
    public PageResponse<BorrowOrderSummaryProjection> getMyOrdersSummary(OrderStatus status, int page, int size) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Service: Get my borrow orders summary for username={}, status={}, page={}, size={}", username, status, page, size);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));


        return getOrdersSummary(user.getId(), status, page, size);
    }


    private PageResponse<BorrowOrderSummaryProjection> getOrdersSummary(
            Long userId, OrderStatus status, int page, int size
    ){
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").ascending());
        Page<BorrowOrderSummaryProjection> pageData = borrowOrderRepository.findAllOrdersSummary(userId, status, pageable);

        return PageResponse.from(pageData, page, size);
    }

    private BorrowOrderResponse mapToBorrowOrderResponse(BorrowOrder borrowOrder){
        // Map cơ bản bằng mapper
        BorrowOrderResponse response = borrowOrderMapper.toBorrowOrderResponse(borrowOrder);

        // Gán fullName của user
        if(borrowOrder.getUserId() != null){
            userRepository.findById(borrowOrder.getUserId()).ifPresent(user ->{
                response.setFullName(user.getFullName());
            });
        }

        // Lấy danh sách chi tiết mượn và book title
        List<BorrowOrderDetail>  details = borrowOrderDetailRepository.findAllByOrderId(borrowOrder.getId());
        if(details != null && !details.isEmpty()){
            Set<Long> bookIds = details.stream().map(BorrowOrderDetail::getBookId)
                    .collect(Collectors.toSet());

            Map<Long, Book> bookMap = bookRepository.findAllById(bookIds).stream()
                    .collect(Collectors.toMap(Book::getId, Function.identity()));

            List<BorrowOrderDetailResponse> detailResponses = details.stream().map(
                    detail -> {
                        Book book = bookMap.get(detail.getBookId());
                        return BorrowOrderDetailResponse.builder()
                                .id(detail.getId())
                                .bookId(detail.getBookId())
                                .bookTitle(book != null ? book.getTitle() : null)
                                .quantity(detail.getQuantity())
                                .build();
                    }).toList();

            response.setOrderDetails(detailResponses);

        }
        return response;
    }
}


