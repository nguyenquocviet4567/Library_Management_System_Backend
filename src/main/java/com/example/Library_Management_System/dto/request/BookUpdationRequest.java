package com.example.Library_Management_System.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookUpdationRequest {
    // Không dùng @NotBlank để cho phép client không truyền nếu không muốn đổi title
    @Size(max = 255, message = "BOOK_TITLE_TOO_LONG")
    String title;

    @Size(max = 100, message = "BOOK_AUTHOR_TOO_LONG")
    String author;

    // Không dùng @NotNull để cho phép bỏ qua nếu không sửa năm xuất bản
    @Min(value = 1000, message = "INVALID_BOOK_PUBLICATION_YEAR_MIN")
    @Max(value = 2026, message = "BOOK_PUBLICATION_YEAR_FUTURE")
    Integer publicationYear;

    // Không dùng @NotNull để cho phép bỏ qua nếu không sửa số lượng
    @Min(value = 0, message = "INVALID_BOOK_QUANTITY_MIN")
    Integer quantity;

    // Khi update được phép bỏ qua Category_Id
    @Positive(message = "INVALID_BOOK_CATEGORY_ID")
    Long categoryId;
}
