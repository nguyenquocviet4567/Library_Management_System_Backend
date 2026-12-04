package com.example.Library_Management_System.controller;

import com.example.Library_Management_System.dto.request.*;
import com.example.Library_Management_System.dto.response.ApiResponse;
import com.example.Library_Management_System.dto.response.AuthResponse;
import com.example.Library_Management_System.dto.response.IntrospectResponse;
import com.example.Library_Management_System.service.AuthService;
import com.example.Library_Management_System.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication APIs")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthController {

    AuthService authService;
    EmailService emailService;

    // POST /auth/login (hoặc /auth/token) -> HTTP 200 OK
    @PostMapping("/login")
    @Operation(summary = "Đăng nhập", description = "Xác thực username/password và trả về Access Token")
    public ResponseEntity<ApiResponse<AuthResponse>> authenticate(@RequestBody @Valid AuthenticationRequest request) {
        var result = authService.authenticate(request);

        return ResponseEntity.ok(
                ApiResponse.<AuthResponse>builder()
                        .code(1000)
                        .result(result)
                        .build()
        );
    }

    // POST /auth/introspect -> HTTP 200 OK
    @PostMapping("/introspect")
    @Operation(summary = "Kiểm tra Token", description = "Kiểm tra xem Token có hợp lệ, chưa hết hạn và chưa bị logout hay không")
    public ResponseEntity<ApiResponse<IntrospectResponse>> introspect(@RequestBody @Valid IntrospectRequest request) {
        var result = authService.introspect(request);

        return ResponseEntity.ok(
                ApiResponse.<IntrospectResponse>builder()
                        .code(1000)
                        .result(result)
                        .build()
        );
    }

    // POST /auth/logout -> HTTP 200 OK
    @PostMapping("/logout")
    @Operation(summary = "Đăng xuất", description = "Vô hiệu hóa Token bằng cách đưa JWT ID vào danh sách đen (Blacklist)")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestBody @Valid LogoutRequest request) {
        authService.logout(request);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .build()
        );
    }

    // Gửi otp Lấy lại mật khẩu
    @PostMapping("/forgot-password")
    @Operation(summary = "Quên mật khẩu", description = "Gửi mã OTP 6 số có hiệu lực 5 phút về email người dùng")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@RequestBody @Valid ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("Mã OTP đã được gửi tới email của bạn")
                        .build());
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Xác thực mã OTP", description = "Kiểm tra mã OTP 6 số có chính xác và còn hiệu lực hay không")
    public ResponseEntity<ApiResponse<Void>> verifyOtp(@RequestBody @Valid VerifyOtpRequest request) {
        authService.verifyOtp(request);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("Xác thực OTP thành công")
                        .build()
        );
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Đặt lại mật khẩu mới", description = "Cập nhật mật khẩu mới sau khi xác thực mã OTP thành công")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@RequestBody @Valid ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("Đặt lại mật khẩu thành công")
                        .build()
        );
    }



}