package com.example.Library_Management_System.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BorrowOrderDetailRequest {

    @NotNull(message = "BOOK_ID_NULL")
    @Positive(message = "INVALID_BOOK_ID")
    Long bookId;

    @NotNull(message = "QUANTITY_NULL")
    @Min(value = 1, message = "INVALID_QUANTITY")
    Integer quantity;
}
