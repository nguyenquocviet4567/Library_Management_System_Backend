package com.example.Library_Management_System.dto.request;

import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CategoryUpdationRequest {
    // Không có @NotBlank: để null hoặc "" nghĩa là KHÔNG đổi tên.
    // Nếu có gửi name thì vẫn kiểm tra độ dài (đặt max giống CategoryRequest của bạn).
    @Size(max = 100, message = "CATEGORY_NAME_TOO_LONG")
    String name;

    // Để null nghĩa là không đổi description
    String description;
}
