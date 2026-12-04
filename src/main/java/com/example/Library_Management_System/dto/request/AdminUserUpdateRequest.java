package com.example.Library_Management_System.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AdminUserUpdateRequest {

    @Size(min = 8, message = "INVALID_PASSWORD")
    String password;

    @Size(min = 8, max = 100, message = "INVALID_FULLNAME")
    String fullName;

    @Email(message = "INVALID_EMAIL")
    String email;

    @Pattern(regexp = "^(03|05|07|08|09)\\d{8}$", message = "INVALID_PHONE")
    String phone;

    Set<Long> roles;
}
