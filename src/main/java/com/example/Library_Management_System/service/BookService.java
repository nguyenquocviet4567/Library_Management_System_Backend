//package com.example.Library_Management_System.service;
//
//import com.example.Library_Management_System.domain.entity.Book;
//import com.example.Library_Management_System.dto.projection.BookSummaryProjection;
//import com.example.Library_Management_System.dto.request.BookCreationRequest;
//import com.example.Library_Management_System.dto.request.BookUpdationRequest;
//import com.example.Library_Management_System.dto.response.BookResponse;
//import com.example.Library_Management_System.dto.response.PageResponse;
//import com.example.Library_Management_System.exception.AppException;
//import com.example.Library_Management_System.exception.ErrorCode;
//import com.example.Library_Management_System.mapper.BookMapper;
//import com.example.Library_Management_System.repository.BookRepository;
//import com.example.Library_Management_System.repository.BorrowOrderDetailRepository;
//import com.example.Library_Management_System.repository.CategoryRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.Set;
//
//@Service
//@Slf4j
//@RequiredArgsConstructor
//public class BookService {
//
//    // Chỉ cho phép sắp xếp theo các field này (đổi cho khớp với entity Book của bạn)
//    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "title", "publicationYear");
//    private static final int MAX_PAGE_SIZE = 100;
//
//    private final BookRepository bookRepository;
//    private final BookMapper bookMapper;
//    private final CategoryRepository categoryRepository;
//    private final BorrowOrderDetailRepository borrowOrderDetailRepository;
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional
//    public BookResponse create(BookCreationRequest request) {
//        log.info("Service: Create book with title={}", request.getTitle());
//
//        // 1. Kiểm tra tên sách đã tồn tại chưa
//        // (race condition vẫn có thể xảy ra -> DB cần unique constraint trên title,
//        //  lỗi sẽ được GlobalExceptionHandler bắt qua DataIntegrityViolationException)
//        if (bookRepository.existsByTitle(request.getTitle())) {
//            throw new AppException(ErrorCode.BOOK_EXISTED);
//        }
//
//        // 2. Kiểm tra danh mục có tồn tại không (categoryId cần @NotNull trên DTO)
//        if (!categoryRepository.existsById(request.getCategoryId())) {
//            throw new AppException(ErrorCode.CATEGORY_NOT_EXISTED);
//        }
//
//        // 3. Map DTO sang Entity & gán categoryId trực tiếp
//        Book book = bookMapper.toBook(request);
//        book.setCategoryId(request.getCategoryId());
//
//        return bookMapper.toBookResponse(bookRepository.save(book));
//    }
//
//    // Lấy danh sách Book hỗ trợ phân trang, sắp xếp, lọc theo categoryId, tìm kiếm theo keyword
//    @Transactional(readOnly = true)
//    public PageResponse<BookSummaryProjection> getAll(
//            String keyword,
//            Long categoryId,
//            int page,
//            int size,
//            String sortBy,
//            String sortDir
//    ) {
//        log.info("Service: Find all books with keyword={}, categoryId={}, page={}, size={}", keyword, categoryId, page, size);
//
//        // 1. Kiểm tra tham số phân trang (tránh IllegalArgumentException -> 500, và chặn size quá lớn)
//        if (page < 1 || size < 1 || size > MAX_PAGE_SIZE) {
//            throw new AppException(ErrorCode.INVALID_PAGE_PARAM);
//        }
//
//        // 2. Kiểm tra field sắp xếp (tránh PropertyReferenceException -> 500)
//        String sortField = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy.trim();
//        if (!SORTABLE_FIELDS.contains(sortField)) {
//            throw new AppException(ErrorCode.INVALID_SORT_FIELD);
//        }
//
//        // 3. Chuẩn hóa keyword (chuyển chuỗi rỗng "" hoặc "  " về null)
//        String searchKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
//
//        // 4. Cấu hình sắp xếp (sortDir null hoặc khác "desc" thì mặc định asc)
//        Sort sort = "desc".equalsIgnoreCase(sortDir)
//                ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();
//
//        // 5. Phân trang
//        Pageable pageable = PageRequest.of(page - 1, size, sort); // PageRequest đếm từ index 0
//
//        // 6. Lấy dữ liệu qua Projection từ Repository
//        Page<BookSummaryProjection> bookPage = bookRepository.searchBooks(searchKeyword, categoryId, pageable);
//
//        return PageResponse.<BookSummaryProjection>builder()
//                .items(bookPage.getContent())
//                .page(bookPage.getNumber() + 1) // Trả về page dạng 1-based cho client
//                .size(bookPage.getSize())
//                .totalElements(bookPage.getTotalElements())
//                .totalPages(bookPage.getTotalPages())
//                .build();
//    }
//
//    @Transactional(readOnly = true)
//    public BookResponse findById(Long id) {
//        log.info("Service: Find book with id={}", id);
//
//        Book book = bookRepository.findById(id)
//                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_EXISTED));
//
//        return bookMapper.toBookResponse(book);
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional
//    public BookResponse update(Long id, BookUpdationRequest request) {
//        log.info("Service: Update book with id={}", id);
//
//        Book book = bookRepository.findById(id)
//                .orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_EXISTED));
//
//        // Đổi title thì không được trùng với sách khác
//        if (request.getTitle() != null
//            && bookRepository.existsByTitleAndIdNot(request.getTitle(), id)) {
//            throw new AppException(ErrorCode.BOOK_EXISTED);
//        }
//
//        // Nếu thay đổi categoryId, kiểm tra sự tồn tại của danh mục mới
//        if (request.getCategoryId() != null) {
//            if (!categoryRepository.existsById(request.getCategoryId())) {
//                throw new AppException(ErrorCode.CATEGORY_NOT_EXISTED);
//            }
//            book.setCategoryId(request.getCategoryId());
//        }
//
//        // Map các thông tin khác từ request vào book
//        bookMapper.updateBook(book, request);
//
//        return bookMapper.toBookResponse(bookRepository.save(book));
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional
//    public void delete(Long id) {
//        log.info("Service: Delete book with id={}", id);
//
//        if (!bookRepository.existsById(id)) {
//            throw new AppException(ErrorCode.BOOK_NOT_EXISTED);
//        }
//
//        // Kiểm tra ràng buộc dữ liệu trước khi xóa
//        // (nếu vẫn lọt do race condition, foreign key ở DB sẽ chặn
//        //  và GlobalExceptionHandler trả DATA_CONFLICT)
//        checkBorrowOrderDetailBeforeDelete(id);
//
//        bookRepository.deleteById(id);
//    }
//
//    private void checkBorrowOrderDetailBeforeDelete(Long bookId) {
//        if (borrowOrderDetailRepository.existsByBookId(bookId)) {
//            throw new AppException(ErrorCode.BOOK_HAS_BORROW_ORDER_DETAILS);
//        }
//    }
//}


package com.example.Library_Management_System.service;

import com.example.Library_Management_System.domain.entity.Book;
import com.example.Library_Management_System.domain.entity.Category;
import com.example.Library_Management_System.dto.projection.BookSummaryProjection;
import com.example.Library_Management_System.dto.request.BookCreationRequest;
import com.example.Library_Management_System.dto.request.BookUpdationRequest;
import com.example.Library_Management_System.dto.response.BookResponse;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.exception.AppException;
import com.example.Library_Management_System.exception.ErrorCode;
import com.example.Library_Management_System.mapper.BookMapper;
import com.example.Library_Management_System.repository.BookRepository;
import com.example.Library_Management_System.repository.BorrowOrderDetailRepository;
import com.example.Library_Management_System.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookService {

    // Chỉ cho phép sắp xếp theo các field này
    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "title", "author", "publicationYear", "quantity");
    private static final int MAX_PAGE_SIZE = 100;

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final CategoryRepository categoryRepository;
    private final BorrowOrderDetailRepository borrowOrderDetailRepository;

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BookResponse create(BookCreationRequest request) {
        log.info("Service: Create book with title={}", request.getTitle());

        // 1. Kiểm tra tên sách đã tồn tại chưa
        if (bookRepository.existsByTitle(request.getTitle())) {
            throw new AppException(ErrorCode.BOOK_EXISTED);
        }

        // 2. Lấy danh mục (vừa kiểm tra tồn tại vừa có categoryName)
        Category category = getCategoryOrThrow(request.getCategoryId());

        // 3. Map DTO sang Entity & gán categoryId trực tiếp
        Book book = bookMapper.toBook(request);
        book.setCategoryId(request.getCategoryId());

        return toResponse(bookRepository.save(book), category);
    }

    // Lấy danh sách Book hỗ trợ phân trang, sắp xếp, lọc theo categoryId, tìm kiếm theo keyword
    @Transactional(readOnly = true)
    public PageResponse<BookSummaryProjection> getAll(
            String keyword,
            Long categoryId,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        log.info("Service: Find all books with keyword={}, categoryId={}, page={}, size={}", keyword, categoryId, page, size);

        // 1. Âm thầm sửa page/size về giá trị hợp lệ (page >= 1, 1 <= size <= MAX_PAGE_SIZE)
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        // 2. Kiểm tra field sắp xếp (tránh PropertyReferenceException -> 500)
        String sortField = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy.trim();
        if (!SORTABLE_FIELDS.contains(sortField)) {
            throw new AppException(ErrorCode.INVALID_SORT_FIELD);
        }

        // 3. Chuẩn hóa keyword (chuyển chuỗi rỗng "" hoặc "  " về null)
        String searchKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;

        // 4. Cấu hình sắp xếp (sortDir null hoặc khác "desc" thì mặc định asc)
        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();

        // 5. Phân trang
        Pageable pageable = PageRequest.of(page - 1, size, sort); // PageRequest đếm từ index 0

        // 6. Lấy dữ liệu qua Projection từ Repository
        Page<BookSummaryProjection> bookPage = bookRepository.searchBooks(searchKeyword, categoryId, pageable);

        return PageResponse.from(bookPage, page, size);
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        log.info("Service: Find book with id={}", id);

        Book book = getBookOrThrow(id);
        Category category = getCategoryOrThrow(book.getCategoryId());

        return toResponse(book, category);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BookResponse update(Long id, BookUpdationRequest request) {
        log.info("Service: Update book with id={}", id);

        Book book = getBookOrThrow(id);

        // Đổi title thì không được trùng với sách khác
        if (request.getTitle() != null && bookRepository.existsByTitleAndIdNot(request.getTitle(), id)) {
            throw new AppException(ErrorCode.BOOK_EXISTED);
        }

        // Xác định category của sách sau khi cập nhật, chỉ tốn 1 query:
        // - client gửi categoryId mới: dùng category mới (đồng thời kiểm tra tồn tại)
        // - không gửi: giữ category hiện tại của sách
        Long targetCategoryId = request.getCategoryId() != null ? request.getCategoryId() : book.getCategoryId();
        Category category = getCategoryOrThrow(targetCategoryId);
        book.setCategoryId(category.getId());

        // Map các thông tin khác từ request vào book
        bookMapper.updateBook(book, request);

        Book savedBook = bookRepository.save(book);

       return toResponse(savedBook, category);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void delete(Long id) {
        log.info("Service: Delete book with id={}", id);

        if (!bookRepository.existsById(id)) {
            throw new AppException(ErrorCode.BOOK_NOT_EXISTED);
        }

        // Kiểm tra ràng buộc dữ liệu trước khi xóa
        // (nếu vẫn lọt do race condition, foreign key ở DB sẽ chặn
        //  và GlobalExceptionHandler trả DATA_CONFLICT)
        checkBorrowOrderDetailBeforeDelete(id);

        bookRepository.deleteById(id);
    }


    // Helper
    private Book getBookOrThrow(Long id){
        return bookRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.BOOK_NOT_EXISTED));
    }

    private Category getCategoryOrThrow(Long categoryId){
        return categoryRepository.findById(categoryId).orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_EXISTED));
    }

    // Map Book -> BookResponse và gắn categoryName từ category đã có sẵn (không query thêm)
    private BookResponse toResponse(Book book, Category category){
        BookResponse response = bookMapper.toBookResponse(book);
        response.setCategoryName(category.getName());
        return response;
    }

    private void checkBorrowOrderDetailBeforeDelete(Long bookId) {
        if (borrowOrderDetailRepository.existsByBookId(bookId)) {
            throw new AppException(ErrorCode.BOOK_HAS_BORROW_ORDER_DETAILS);
        }
    }


}