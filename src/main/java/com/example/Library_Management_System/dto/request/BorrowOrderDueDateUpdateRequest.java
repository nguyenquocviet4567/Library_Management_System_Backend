package com.example.Library_Management_System.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BorrowOrderDueDateUpdateRequest {

    @NotNull(message = "DUE_DATE_NULL")
    @Future(message = "INVALID_DUE_DATE")
    LocalDate dueDate;
}
