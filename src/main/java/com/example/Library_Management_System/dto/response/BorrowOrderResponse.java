package com.example.Library_Management_System.dto.response;

import com.example.Library_Management_System.enums.OrderStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BorrowOrderResponse {
   Long id;
   Long userId;
   String fullName;
   LocalDate borrowDate;
   LocalDate dueDate;
   LocalDate returnDate;
   OrderStatus orderStatus;
   List<BorrowOrderDetailResponse> orderDetails;
}
