package com.example.Library_Management_System.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookResponse {
    Long id;
    String title;
    String author;
    Integer publicationYear;
    Integer quantity;
    Long categoryId;
    String categoryName;
}
