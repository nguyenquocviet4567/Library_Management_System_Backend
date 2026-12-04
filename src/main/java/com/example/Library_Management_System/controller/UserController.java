package com.example.Library_Management_System.controller;

import com.example.Library_Management_System.dto.request.AdminUserUpdateRequest;
import com.example.Library_Management_System.dto.request.ChangePasswordRequest;
import com.example.Library_Management_System.dto.request.UserCreationRequest;
import com.example.Library_Management_System.dto.request.UserUpdationRequest;
import com.example.Library_Management_System.dto.response.ApiResponse;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.dto.response.UserResponse;
import com.example.Library_Management_System.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequiredArgsConstructor
@RequestMapping("/users")
@Tag(name = "User", description = "User Management APIs")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {

    UserService userService;

    // 1. POST /users - Tạo tài khoản
    @PostMapping
    @Operation(
            summary = "Tạo mới người dùng",
            description = "Tạo tài khoản mới với quyền mặc định là ROLE_USER")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@RequestBody @Valid UserCreationRequest request) {
        log.info("Controller: Create user");
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<UserResponse>builder()
                        .code(1000)
                        .result(userService.createUser(request))
                        .build()
        );
    }

    // 2. GET /users/my-profile - Xem Profile cá nhân
    @GetMapping("/my-profile")
    @Operation(
            summary = "Xem thông tin cá nhân",
            description = "Lấy thông tin profile của User/Admin đang đăng nhập qua Token")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile() {
        log.info("Controller: get myProfile");
        return ResponseEntity.ok(
                ApiResponse.<UserResponse>builder()
                        .code(1000)
                        .result(userService.myProfile())
                        .build()
        );
    }

    // 3. PUT /users/my-profile - Cập nhật Profile cá nhân
    @PutMapping("/my-profile")
    @Operation(summary = "Cập nhật thông tin cá nhân")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(@RequestBody @Valid UserUpdationRequest request) {
        log.info("Controller: Update My Profile");
        return ResponseEntity.ok(
                ApiResponse.<UserResponse>builder()
                        .code(1000)
                        .result(userService.updateMyProfile(request))
                        .build()
        );
    }

    // 4. DELETE /users/my-account - Tự xóa tài khoản cá nhân
    @DeleteMapping("/my-account")
    @Operation(
            summary = "Tự xóa tài khoản cá nhân",
            description = "Người dùng tự xóa tài khoản. Bắt buộc không có đơn mượn PENDING/APPROVED")
    public ResponseEntity<ApiResponse<Void>> deleteMyAccount() {
        log.info("Controller: Delete My Account");
        userService.deleteMyAccount();
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("My Account deleted successfully")
                        .build()
        );
    }

//    // 5. GET /users - ADMIN Lấy danh sách tất cả users
//    @GetMapping
//    @Operation(
//            summary = "Lấy danh sách tất cả người dùng",
//            description = "Yêu cầu quyền ADMIN")
//    public ResponseEntity<ApiResponse<List<UserResponse>>> findAllUsers() {
//        log.info("Controller: Get all users");
//        return ResponseEntity.ok(
//                ApiResponse.<List<UserResponse>>builder()
//                        .code(1000)
//                        .result(userService.findAllUsers())
//                        .build()
//        );
//    }

    // 5. GET /users - ADMIN Lấy danh sách tất cả users
    @GetMapping
    @Operation(
            summary = "Lấy danh sách tất cả người dùng",
            description = "Yêu cầu quyền ADMIN"
    )
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return ResponseEntity.ok(
                ApiResponse.<PageResponse<UserResponse>>builder()
                        .code(1000)
                        .result(userService.getAll(page, size))
                        .build()
        );
    }

    // 6. PUT /users/{id} - ADMIN Cập nhật user theo ID
    @PutMapping("/{id}")
    @Operation(
            summary = "ADMIN cập nhật thông tin người dùng",
            description = "Cho phép Admin sửa thông tin, đổi mật khẩu hoặc cập nhật lại danh sách Roles")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable("id") Long id,
            @RequestBody @Valid AdminUserUpdateRequest request
    ) {
        log.info("Controller: Update user by admin");
        return ResponseEntity.ok(
                ApiResponse.<UserResponse>builder()
                        .code(1000)
                        .result(userService.updateUser(id, request))
                        .build()
        );
    }

    // 7. DELETE /users/{id} - ADMIN Xóa user theo ID
    @DeleteMapping("/{id}")
    @Operation(
            summary = "ADMIN xóa tài khoản người dùng bằng userId",
            description = "Yêu cầu quyền ADMIN. Hệ thống sẽ gỡ liên kết các đơn hàng cũ (RETURNED/REJECTED) về NULL trước khi xóa")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable("id") Long id) {
        log.info("Controller: Admin Delete User By UserId");
        userService.deleteUser(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("User has been deleted successfully")
                        .build()
        );
    }

    // 8. CHANGE PASSWORD
    @PutMapping("/change-password")
    @Operation(
            summary = "Đổi mật khẩu cá nhân",
            description = "Độc giả tự đổi mật khẩu bằng cách xác nhận lại mật khẩu cũ"
    )
    public ResponseEntity<ApiResponse<Void>> changePassword(@RequestBody @Valid ChangePasswordRequest request){
        log.info("Controller: Change Password");
        userService.changePassword(request);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("User has been change password successfully")
                        .build()
        );
    }
}