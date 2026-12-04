package com.example.Library_Management_System.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChangePasswordRequest {

    @NotBlank(message = "OLD_PASSWORD_EMPTY")
    String oldPassword;

    @NotBlank(message = "NEW_PASSWORD_EMPTY")
    @Size(min = 8, message = "INVALID_PASSWORD")
    String newPassword;
}
