package com.example.Library_Management_System.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BorrowOrderCreationRequest {

//    @NotNull(message = "USER_ID_NULL")
//    @Positive(message = "INVALID_USER_ID")
//   Long userId;

    @NotNull(message = "DUE_DATE_NULL")
    @Future(message = "INVALID_DUE_DATE")
   LocalDate dueDate;

    @NotEmpty(message = "ORDER_ITEMS_EMPTY")
    @Valid   // Thêm @Valid để kiểm tra validation của BorrowOrderDetailRequest
   List<BorrowOrderDetailRequest> items;
}
