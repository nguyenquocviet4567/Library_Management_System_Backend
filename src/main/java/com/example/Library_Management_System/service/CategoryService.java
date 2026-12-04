//package com.example.Library_Management_System.service;
//
//import com.example.Library_Management_System.domain.entity.Category;
//import com.example.Library_Management_System.dto.request.CategoryRequest;
//import com.example.Library_Management_System.dto.response.CategoryResponse;
//import com.example.Library_Management_System.dto.response.PageResponse;
//import com.example.Library_Management_System.exception.AppException;
//import com.example.Library_Management_System.exception.ErrorCode;
//import com.example.Library_Management_System.mapper.CategoryMapper;
//import com.example.Library_Management_System.repository.BookRepository;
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
//import java.util.List;
//
//@Service
//@Slf4j
//@RequiredArgsConstructor
//public class CategoryService {
//
//    private final CategoryRepository categoryRepository;
//    private final CategoryMapper categoryMapper;
//    private final BookRepository bookRepository;
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional
//    public CategoryResponse create(CategoryRequest request) {
//        log.info("Service: Create category with name={}", request.getName());
//
//        if (categoryRepository.existsByName(request.getName())) {
//            throw new AppException(ErrorCode.CATEGORY_EXISTED);
//        }
//
//        Category category = categoryMapper.toCategory(request);
//
//        return categoryMapper.toCategoryResponse(categoryRepository.save(category));
//    }
//
//    @Transactional(readOnly = true) //chỉ đọc
//    // Lấy ra danh sách category và hỗ trợ phân trang
//    public PageResponse<CategoryResponse> getAll(int page, int size) {
//        log.info("Service: Find all categories");
//
//        page = Math.max(page, 1);
//        size = Math.min(Math.max(size, 1), 100);
//
//        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").descending());
//        Page<CategoryResponse> pageData = categoryRepository.findAll(pageable).map(categoryMapper::toCategoryResponse);
//
//        return PageResponse.from(pageData, page, size);
//        // categoryMapper::toCategoryResponse === category -> categoryMapper.toCategoryResponse(category)
//    }
//
//    @Transactional(readOnly = true)
//    public CategoryResponse findById(Long id) {
//        log.info("Service: Find category with id={}", id);
//        Category category = categoryRepository.findById(id).orElseThrow(
//                () -> new AppException(ErrorCode.CATEGORY_NOT_EXISTED));
//
//        return categoryMapper.toCategoryResponse(category);
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional
//    public CategoryResponse update(Long id, CategoryRequest request) {
//        log.info("Service: Update category with id={}, newName={}", id, request.getName());
//
//        // Kiểm tra xem category có tồn tại không
//        Category category = categoryRepository.findById(id).orElseThrow(
//                () -> new AppException(ErrorCode.CATEGORY_NOT_EXISTED));
//
//        // Kiểm tra xem có tồn tại Category nào trùng tên khác Id không
//        if (categoryRepository.existsByNameAndIdNot(request.getName(), id)) {
//            throw new AppException(ErrorCode.CATEGORY_EXISTED);
//        }
//
//        categoryMapper.updateCategory(category, request);
//
//        return categoryMapper.toCategoryResponse(categoryRepository.save(category));
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional
//    public void delete(Long id) {
//        log.info("Service: Delete category with id={}", id);
//
//        // Kiểm tra nếu category không tồn tại
//        if (!categoryRepository.existsById(id)) {
//            throw new AppException(ErrorCode.CATEGORY_NOT_EXISTED);
//        }
//
//        // Kiểm tra khóa ngoại ở table Book trước khi xóa
//        if (bookRepository.existsByCategoryId(id)) {
//            throw new AppException(ErrorCode.CATEGORY_HAS_BOOKS);
//        }
//
//        categoryRepository.deleteById(id);
//    }
//}


package com.example.Library_Management_System.service;

import com.example.Library_Management_System.domain.entity.Category;
import com.example.Library_Management_System.dto.request.CategoryCreationRequest;
import com.example.Library_Management_System.dto.request.CategoryUpdationRequest;
import com.example.Library_Management_System.dto.response.CategoryResponse;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.exception.AppException;
import com.example.Library_Management_System.exception.ErrorCode;
import com.example.Library_Management_System.mapper.CategoryMapper;
import com.example.Library_Management_System.repository.BookRepository;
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

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryService {

    private static final int MAX_PAGE_SIZE = 100;

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final BookRepository bookRepository;

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CategoryResponse create(CategoryCreationRequest request) {
        log.info("Service: Create category with name={}", request.getName());

        // Chuẩn hóa tên: bỏ khoảng trắng đầu/cuối (name cần @NotBlank trên DTO nên không null)
        String name = request.getName().trim();

        // Kiểm tra trùng tên, không phân biệt hoa thường
        // (race condition vẫn có thể xảy ra -> cột name cần unique constraint,
        //  lỗi sẽ được GlobalExceptionHandler bắt qua DataIntegrityViolationException)
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new AppException(ErrorCode.CATEGORY_EXISTED);
        }

        Category category = categoryMapper.toCategory(request);
        category.setName(name); // lưu bản đã trim

        return categoryMapper.toCategoryResponse(categoryRepository.save(category));
    }

    // Lấy ra danh sách category và hỗ trợ phân trang
    @Transactional(readOnly = true)
    public PageResponse<CategoryResponse> getAll(int page, int size) {
        log.info("Service: Find all categories");

        // Âm thầm sửa page/size về giá trị hợp lệ (page >= 1, 1 <= size <= MAX_PAGE_SIZE)
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").ascending());
        Page<CategoryResponse> pageData = categoryRepository.findAll(pageable).map(categoryMapper::toCategoryResponse);

        return PageResponse.from(pageData, page, size);
        // categoryMapper::toCategoryResponse === category -> categoryMapper.toCategoryResponse(category)
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        log.info("Service: Find category with id={}", id);
        Category category = categoryRepository.findById(id).orElseThrow(
                () -> new AppException(ErrorCode.CATEGORY_NOT_EXISTED));

        return categoryMapper.toCategoryResponse(category);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CategoryResponse update(Long id, CategoryUpdationRequest request) {
        log.info("Service: Update category with id={}, newName={}", id, request.getName());

        // Kiểm tra xem category có tồn tại không
        Category category = categoryRepository.findById(id).orElseThrow(
                () -> new AppException(ErrorCode.CATEGORY_NOT_EXISTED));

        String name = (request.getName() == null || request.getName().isBlank()) ? null: request.getName().trim();
        request.setName(name); // lưu bản đã trim

        // Kiểm tra có category nào khác (khác id) trùng tên không, không phân biệt hoa thường
        if (name != null && categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new AppException(ErrorCode.CATEGORY_EXISTED);
        }

        categoryMapper.updateCategory(category, request);


        return categoryMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void delete(Long id) {
        log.info("Service: Delete category with id={}", id);

        // Kiểm tra nếu category không tồn tại
        if (!categoryRepository.existsById(id)) {
            throw new AppException(ErrorCode.CATEGORY_NOT_EXISTED);
        }

        // Kiểm tra sách đang dùng category này trước khi xóa
        // (nếu vẫn lọt do race condition, foreign key ở DB sẽ chặn
        //  và GlobalExceptionHandler trả DATA_CONFLICT)
        if (bookRepository.existsByCategoryId(id)) {
            throw new AppException(ErrorCode.CATEGORY_HAS_BOOKS);
        }

        categoryRepository.deleteById(id);
    }
}
