package com.example.Library_Management_System.exception;

import com.example.Library_Management_System.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
//import org.hibernate.exception.ConstraintViolationException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final String MIN_ATTRIBUTE = "min";

    /**
     * Lưới an toàn cuối cùng: bắt MỌI exception chưa có handler riêng
     * (NullPointerException, lỗi DB, lỗi code...).
     * Trả 500 và ghi log chi tiết để bạn tìm nguyên nhân.
     * Spring luôn chọn handler cụ thể nhất, nên handler này chỉ chạy khi không có handler nào khớp hơn.
     */
    @ExceptionHandler(value = Exception.class)
    ResponseEntity<ApiResponse> handlingRuntimeException(Exception ex){
        log.error("Uncategorized exception:", ex);
        ErrorCode errorCode =  ErrorCode.UNCATEGORIZED_EXCEPTION;

        return ResponseEntity.status(errorCode.getStatusCode())
                .body(ApiResponse.builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());
    }

    /**
     * Request gửi lên sai định dạng, trả 400 INVALID_KEY:
     * - MissingServletRequestParameterException: thiếu @RequestParam bắt buộc
     *   (ví dụ gọi PATCH /borrow_orders/2/status mà không có ?orderStatus=...)
     * - MethodArgumentTypeMismatchException: sai kiểu dữ liệu của param/path
     *   (ví dụ ?orderStatus=ABC không có trong enum, hoặc id = "abc" thay vì số)
     * - HttpMessageNotReadableException: JSON body sai cú pháp hoặc sai kiểu
     *   (ví dụ dueDate không phải ngày hợp lệ, thiếu dấu ngoặc, body rỗng)
     */
    @ExceptionHandler({MissingServletRequestParameterException.class,
                        MethodArgumentTypeMismatchException.class,
                        HttpMessageNotReadableException.class
    })
    ResponseEntity<ApiResponse> handlingArgException(Exception ex){

        ErrorCode errorCode = ErrorCode.INVALID_KEY;

        return ResponseEntity.status(errorCode.getStatusCode())
                .body(ApiResponse.builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());
    }



    /**
     * Lỗi validation của @Valid trên @RequestBody (@NotNull, @NotBlank, @Min, @Email...).
     * Lấy message của annotation (ví dụ message = "INVALID_BOOK_TITLE"),
     * dùng ErrorCode.valueOf để tra ra đúng mã lỗi và status của field đó.
     * Nếu message không trùng tên ErrorCode nào thì trả INVALID_KEY.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse> handlingMethodArgumentNotValid(MethodArgumentNotValidException ex){
        ErrorCode errorCode = ErrorCode.INVALID_KEY;

        FieldError fieldError = ex.getBindingResult().getFieldError();
        if(fieldError != null && fieldError.getDefaultMessage() != null) {
            try {
                errorCode = ErrorCode.valueOf(fieldError.getDefaultMessage());
            } catch(IllegalArgumentException e) {
                log.warn("Validation message '{}' is not an ErrorCode key", fieldError.getDefaultMessage());
            }
        }

        return ResponseEntity.status(errorCode.getStatusCode())
                .body(ApiResponse.builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());

    }


    private String mapAttribute(String message, Map<String, Object> attributes) {
        String minValue = String.valueOf(attributes.get(MIN_ATTRIBUTE));

        return message.replace("{" + MIN_ATTRIBUTE + "}" , minValue);
    }


    /**
     * Đã đăng nhập nhưng không đủ quyền, trả 403.
     * Ví dụ: USER gọi API có @PreAuthorize("hasRole('ADMIN')").
     * Lưu ý: lỗi chưa đăng nhập / token sai (401) xảy ra ở Security filter,
     * không đi qua đây mà do AuthenticationEntryPoint xử lý.
     */
    @ExceptionHandler(value = AccessDeniedException.class)
    ResponseEntity<ApiResponse> handlingAccessDeniedException(AccessDeniedException ex){
        ErrorCode errorCode = ErrorCode.UNAUTHORIZED;

        return ResponseEntity.status(errorCode.getStatusCode())
                .body(ApiResponse.builder()
                    .code(errorCode.getCode())
                    .message(errorCode.getMessage())
                    .build());
    }

//
//    // Exception bắt lỗi email
//    @ExceptionHandler(value = DataIntegrityViolationException.class)
//    ResponseEntity<ApiResponse> handlingDataIntegrityException(DataIntegrityViolationException ex){
//        ErrorCode errorCode = ErrorCode.INVALID_EMAIL;
//
//        return ResponseEntity.status(errorCode.getStatusCode())
//                .body(ApiResponse.builder()
//                        .code(errorCode.getCode())
//                        .message(errorCode.getMessage())
//                        .build());
//    }


    /**
     * Lỗi nghiệp vụ do chính code chủ động ném ra:
     * throw new AppException(ErrorCode.xxx) trong service.
     * Status (404, 400...) lấy từ ErrorCode nên mỗi lỗi ra đúng mã riêng.
     */
    @ExceptionHandler(value = AppException.class)
    ResponseEntity<ApiResponse> handlingAppException(AppException ex){
        ErrorCode errorCode = ex.getErrorCode();

        return ResponseEntity.status(errorCode.getStatusCode())  // dùng status của enum, không trả cứng 400
                .body(ApiResponse.builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());

    }

    /**
     * Hàm dùng chung: nhận ErrorCode rồi dựng ResponseEntity có body ApiResponse.
     * Gom về một chỗ để các handler bên dưới không phải lặp lại đoạn build response.
     * HTTP status lấy từ ErrorCode, không trả cứng 400.
     */
    private ResponseEntity<ApiResponse> build(ErrorCode errorCode) {
        return ResponseEntity.status(errorCode.getStatusCode())
                .body(ApiResponse.builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());
    }

    /**
     * Gọi sai HTTP method, trả 405.
     * Ví dụ: gọi GET vào API chỉ nhận POST.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ApiResponse> handlingMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return build(ErrorCode.METHOD_NOT_ALLOWED);
    }

    /**
     * Sai hoặc thiếu Content-Type, trả 415.
     * Ví dụ: gửi body JSON nhưng không đặt header Content-Type: application/json
     * (hoặc gửi dạng text/plain, form-data trong khi API chỉ nhận JSON).
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ApiResponse> handlingMediaType(HttpMediaTypeNotSupportedException ex) {
        return build(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
    }

    /**
     * Gọi vào URL không tồn tại, trả 404.
     * - NoResourceFoundException: Spring Boot 3.2+ ném ra khi không có controller/static resource khớp.
     * - NoHandlerFoundException: các phiên bản cũ hơn (hoặc khi bật throw-exception-if-no-handler-found).
     * Khác với USER_NOT_FOUND: đây là sai đường dẫn, không phải không có dữ liệu.
     */
    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    ResponseEntity<ApiResponse> handlingNotFound(Exception ex) {
        return build(ErrorCode.RESOURCE_NOT_FOUND);
    }

    /**
     * Vi phạm ràng buộc của database, trả 409.
     * Ví dụ: trùng giá trị cột unique (email, username),
     * xóa bản ghi đang bị bảng khác tham chiếu (foreign key).
     * Chỉ log ra server, không trả ex.getMessage() cho client vì có chứa chi tiết SQL/constraint.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiResponse> handlingDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation", ex);
        return build(ErrorCode.DATA_CONFLICT);
    }

    /**
     * Lỗi validate của @RequestParam / @PathVariable khi dùng @Validated trên controller
     * (ví dụ @Min, @NotBlank đặt trực tiếp trên tham số), trả 400.
     * Lưu ý: lỗi @Valid trên @RequestBody là MethodArgumentNotValidException, đã có handler riêng.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ApiResponse> handlingConstraintViolation(ConstraintViolationException ex) {
        return build(ErrorCode.INVALID_KEY);
    }

}
