package com.example.Library_Management_System.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BorrowOrderDetailResponse {
    Long id;
    Long bookId;
    String bookTitle;
    Integer quantity;

}
