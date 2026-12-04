package com.example.Library_Management_System.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ResetPasswordRequest {

    @NotBlank(message = "EMAIL_EMPTY")
    @Email(message = "INVALID_EMAIL")
    String email;

    @NotBlank(message = "OTP_EMPTY")
    @Pattern(regexp = "^\\d{6}$", message = "INVALID_OTP_FORMAT")
    String otpCode;

    @NotBlank(message = "NEW_PASSWORD_EMPTY")
    @Size(min = 8, message = "INVALID_PASSWORD")
    String newPassword;

    @NotBlank(message = "CONFIRM_NEW_PASSWORD_EMPTY")
    String confirmPassword;
}
