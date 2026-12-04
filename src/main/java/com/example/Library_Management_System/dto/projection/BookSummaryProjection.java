package com.example.Library_Management_System.dto.projection;

public interface BookSummaryProjection {
    Long getId();
    String getTitle();
    String getAuthor();
    Long getCategoryId();  // mới thêm khi làm front
    String getCategoryName();
    Integer getQuantity();
    Integer getPublicationYear();
}
