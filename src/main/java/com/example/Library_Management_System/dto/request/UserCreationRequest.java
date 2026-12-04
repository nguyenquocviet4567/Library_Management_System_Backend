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
public class UserCreationRequest {

    @NotBlank(message = "USERNAME_EMPTY")
    @Size(min = 5, message = "INVALID_USERNAME")
    String username;

    @NotBlank(message = "PASSWORD_EMPTY")
    @Size(min = 8, message = "INVALID_PASSWORD")
    String password;

    @NotBlank(message = "FULLNAME_EMPTY")
    @Size(min = 8, message = "INVALID_FULLNAME")
    String fullName;

    @NotBlank(message = "EMAIL_EMPTY")
    @Email(message = "INVALID_EMAIL")
    String email;

    @Pattern(regexp = "^(03|05|07|08|09)\\d{8}$", message = "INVALID_PHONE")
    String phone;
}
