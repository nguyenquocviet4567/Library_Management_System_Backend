package com.example.Library_Management_System.dto.projection;

import com.example.Library_Management_System.enums.OrderStatus;

import java.time.LocalDate;

public interface BorrowOrderSummaryProjection {
    Long getId();
    LocalDate getBorrowDate();
    LocalDate getReturnDate();
    LocalDate getDueDate();
    Long getUserId();
    OrderStatus getOrderStatus();
    String getUserFullName();
    Integer getTotalBooks();

}
