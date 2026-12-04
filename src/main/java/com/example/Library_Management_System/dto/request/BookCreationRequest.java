package com.example.Library_Management_System.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookCreationRequest {

    @NotBlank(message = "BOOK_TITLE_EMPTY")
    @Size(max = 255, message = "BOOK_TITLE_TOO_LONG")
    String title;

    // Không rỗng, Không quá dài
    @NotBlank(message = "BOOK_AUTHOR_EMPTY")
    @Size(max = 100, message = "BOOK_AUTHOR_TOO_LONG")
    String author;

    // Không cho null và phải có giá trị min là năm 1000
    @NotNull(message = "BOOK_PUBLICATION_YEAR_EMPTY")
    @Min(value = 1000, message = "INVALID_BOOK_PUBLICATION_YEAR_MIN")
    @Max(value = 2026, message = "BOOK_PUBLICATION_YEAR_FUTURE")
    Integer publicationYear;

    // không cho null và phải có giá trị min là 0
    @NotNull(message = "BOOK_QUANTITY_NULL")
    @Min(value = 0, message = "INVALID_BOOK_QUANTITY_MIN")
    Integer quantity;

    @NotNull(message = "BOOK_CATEGORY_ID_NULL")
    @Positive(message = "INVALID_BOOK_CATEGORY_ID") // categoryId > 0
    Long categoryId;
}
