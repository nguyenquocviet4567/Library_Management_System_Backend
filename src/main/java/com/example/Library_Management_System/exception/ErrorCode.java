
package com.example.Library_Management_System.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {

    // ===== System (9999) =====
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi hệ thống chưa xác định", HttpStatus.INTERNAL_SERVER_ERROR),

    // ===== Request (1001 - 1099) =====
    INVALID_KEY(1001, "Dữ liệu yêu cầu không hợp lệ", HttpStatus.BAD_REQUEST),
    METHOD_NOT_ALLOWED(1002, "Phương thức HTTP không được hỗ trợ", HttpStatus.METHOD_NOT_ALLOWED),
    UNSUPPORTED_MEDIA_TYPE(1003, "Định dạng dữ liệu không được hỗ trợ", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    RESOURCE_NOT_FOUND(1004, "Không tìm thấy tài nguyên yêu cầu", HttpStatus.NOT_FOUND),
    DATA_CONFLICT(1005, "Dữ liệu xung đột với bản ghi đã tồn tại", HttpStatus.CONFLICT),
    INVALID_SORT_FIELD(1006, "Trường sắp xếp không hợp lệ", HttpStatus.BAD_REQUEST),
    INVALID_DATE_FORMAT(1007, "Định dạng ngày không hợp lệ (Yêu cầu: yyyy-MM-dd)", HttpStatus.BAD_REQUEST),

    // ===== Authentication / Authorization (1101 - 1199) =====
    UNAUTHENTICATED(1101, "Phiên đăng nhập đã hết hạn hoặc Token không hợp lệ", HttpStatus.UNAUTHORIZED),
    INVALID_AUTHENTICATED(1102, "Tài khoản hoặc mật khẩu không chính xác", HttpStatus.UNAUTHORIZED),
    TOKEN_EMPTY(1103, "Yêu cầu cung cấp Token xác thực", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(1104, "Bạn không có quyền thực hiện thao tác này", HttpStatus.FORBIDDEN),

    OTP_EMPTY(1105, "Mã OTP không được để trống", HttpStatus.BAD_REQUEST),
    OTP_EXPIRED(1106, "Mã OTP đã hết hạn", HttpStatus.BAD_REQUEST),
    INVALID_OTP_FORMAT(1107, "Mã OTP phải gồm 6 chữ số", HttpStatus.BAD_REQUEST),
    OTP_CODE_NOT_EXISTED(1108, "Không tìm thấy mã OTP theo email", HttpStatus.NOT_FOUND),
    INVALID_OTP_CODE(1109, "Mã OTP không chính xác", HttpStatus.BAD_REQUEST),

    // ===== User (1201 - 1299) =====
    USERNAME_EMPTY(1201, "Tên đăng nhập không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_USERNAME(1202, "Tên đăng nhập phải có ít nhất 5 ký tự", HttpStatus.BAD_REQUEST),
    PASSWORD_EMPTY(1203, "Mật khẩu không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD(1204, "Mật khẩu phải có ít nhất 8 ký tự", HttpStatus.BAD_REQUEST),
    OLD_PASSWORD_EMPTY(1205, "Mật khẩu cũ không được để trống", HttpStatus.BAD_REQUEST),
    NEW_PASSWORD_EMPTY(1206, "Mật khẩu mới không được để trống", HttpStatus.BAD_REQUEST),
    WRONG_OLD_PASSWORD(1207, "Mật khẩu cũ không chính xác", HttpStatus.BAD_REQUEST),
    FULLNAME_EMPTY(1208, "Họ và tên không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_FULLNAME(1209, "Họ và tên phải có ít nhất 8 ký tự", HttpStatus.BAD_REQUEST),
    EMAIL_EMPTY(1210, "Email không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL(1211, "Định dạng email không hợp lệ", HttpStatus.BAD_REQUEST),
    EMAIL_NOT_EXISTED(1212, "Email chưa được đăng ký trong hệ thống", HttpStatus.NOT_FOUND),
    INVALID_PHONE(1213, "Số điện thoại không hợp lệ", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1214, "Tên đăng nhập đã tồn tại trong hệ thống", HttpStatus.BAD_REQUEST),
    EMAIL_EXISTED(1215, "Email đã được sử dụng", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1216, "Người dùng không tồn tại", HttpStatus.NOT_FOUND),
    USER_HAS_BORROW_ORDER(1217, "Không thể xóa người dùng đang có đơn mượn sách", HttpStatus.BAD_REQUEST),

    CONFIRM_NEW_PASSWORD_EMPTY(1218, "Xác nhận mật khẩu mới không được để trống", HttpStatus.BAD_REQUEST),
    PASSWORD_NOT_MATCH(1219, "Xác nhận mật khẩu chưa khớp", HttpStatus.BAD_REQUEST),

    // ===== Category (1301 - 1399) =====
    CATEGORY_NAME_EMPTY(1301, "Tên danh mục không được để trống", HttpStatus.BAD_REQUEST),
    CATEGORY_NAME_TOO_LONG(1302, "Tên danh mục quá dài", HttpStatus.BAD_REQUEST),
    CATEGORY_EXISTED(1303, "Danh mục đã tồn tại", HttpStatus.BAD_REQUEST),
    CATEGORY_NOT_EXISTED(1304, "Danh mục không tồn tại", HttpStatus.NOT_FOUND),
    CATEGORY_HAS_BOOKS(1305, "Không thể xóa danh mục đang có chứa sách", HttpStatus.BAD_REQUEST),

    // ===== Book (1401 - 1499) =====
    BOOK_TITLE_EMPTY(1401, "Tên sách không được để trống", HttpStatus.BAD_REQUEST),
    BOOK_TITLE_TOO_LONG(1402, "Tên sách quá dài", HttpStatus.BAD_REQUEST),
    BOOK_AUTHOR_EMPTY(1403, "Tên tác giả không được để trống", HttpStatus.BAD_REQUEST),
    BOOK_AUTHOR_TOO_LONG(1404, "Tên tác giả quá dài", HttpStatus.BAD_REQUEST),
    BOOK_PUBLICATION_YEAR_EMPTY(1405, "Năm xuất bản không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_BOOK_PUBLICATION_YEAR_MIN(1406, "Năm xuất bản phải lớn hơn năm 1000", HttpStatus.BAD_REQUEST),
    BOOK_PUBLICATION_YEAR_FUTURE(1407, "Năm xuất bản không thể ở tương lai", HttpStatus.BAD_REQUEST),
    BOOK_QUANTITY_NULL(1408, "Số lượng sách không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_BOOK_QUANTITY_MIN(1409, "Số lượng sách tối thiểu phải từ 0 trở lên", HttpStatus.BAD_REQUEST),
    BOOK_CATEGORY_ID_NULL(1410, "Mã danh mục không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_BOOK_CATEGORY_ID(1411, "Mã danh mục không hợp lệ", HttpStatus.BAD_REQUEST),
    BOOK_EXISTED(1412, "Sách đã tồn tại trong hệ thống", HttpStatus.BAD_REQUEST),
    BOOK_NOT_EXISTED(1413, "Sách không tồn tại", HttpStatus.NOT_FOUND),
    BOOK_HAS_BORROW_ORDER_DETAILS(1414, "Không thể xóa sách đang nằm trong đơn mượn", HttpStatus.BAD_REQUEST),

    // ===== Role (1501 - 1599) =====
    ROLE_NAME_EMPTY(1501, "Tên vai trò không được để trống", HttpStatus.BAD_REQUEST),
    ROLE_NAME_TOO_LONG(1502, "Tên vai trò quá dài", HttpStatus.BAD_REQUEST),
    ROLE_EXISTED(1503, "Vai trò đã tồn tại", HttpStatus.BAD_REQUEST),
    ROLE_NOT_EXISTED(1504, "Vai trò không tồn tại", HttpStatus.NOT_FOUND),
    ROLE_IN_USER(1505, "Không thể xóa vai trò đã được gán cho người dùng", HttpStatus.BAD_REQUEST),

    // ===== Borrow Order (1601 - 1699) =====
    DUE_DATE_NULL(1601, "Hạn trả sách không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_DUE_DATE(1602, "Hạn trả sách phải ở mốc thời gian tương lai", HttpStatus.BAD_REQUEST),
    ORDER_ITEMS_EMPTY(1603, "Đơn mượn phải chứa ít nhất 1 quyển sách", HttpStatus.BAD_REQUEST),
    DUPLICATE_BOOK_IN_ORDER(1604, "Sách bị trùng lặp trong danh sách mượn", HttpStatus.BAD_REQUEST),
    BORROW_ORDER_NOT_EXISTED(1605, "Đơn mượn sách không tồn tại", HttpStatus.NOT_FOUND),
    BOOK_OUT_OF_STOCK(1606, "Sách trong kho đã hết, không thể cho mượn", HttpStatus.BAD_REQUEST),
    INVALID_ORDER_STATUS_TRANSITION(1607, "Chuyển trạng thái đơn mượn không hợp lệ", HttpStatus.BAD_REQUEST),
    CANNOT_UPDATE_DUE_DATE(1608, "Không thể gia hạn đơn mượn đã bị từ chối hoặc đã trả", HttpStatus.BAD_REQUEST),

    // ===== Borrow Order Detail (1651 - 1699) =====
    BOOK_ID_NULL(1651, "Mã sách không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_BOOK_ID(1652, "Mã sách không hợp lệ", HttpStatus.BAD_REQUEST),
    QUANTITY_NULL(1653, "Số lượng mượn không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_QUANTITY(1654, "Số lượng mượn tối thiểu phải từ 1 trở lên", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}
