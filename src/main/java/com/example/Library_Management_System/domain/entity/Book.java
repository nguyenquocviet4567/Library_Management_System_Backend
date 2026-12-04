//package com.example.Library_Management_System.domain.entity;
//
//import jakarta.persistence.*;
//import lombok.*;
//import lombok.experimental.FieldDefaults;
//
//@Entity
//@Data
//@Builder
//@Table(name = "books")
//@NoArgsConstructor
//@AllArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE)
//public class Book {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    Long id;
//
//    @Column(unique = true, nullable = false)
//    String title;
//
//    @Column(nullable = false)
//    String author;
//
//    Integer publicationYear;
//
//    @Column(nullable = false)
//    @Builder.Default
//    Integer quantity = 0;
//
//    @ManyToOne
//    @JoinColumn(name = "category_id") // chỉ định tên cột khóa ngoại sẽ được tạo trong bảng books
//    Category category;  // khai báo thuộc tính trong lớp Book
//    // khi lấy thông tin cuốn sách từ csdl lên Java, Hibernate
//    // sẽ tự động ép dữ liệu khóa ngoại category_id thành đối tượng category
//    // ví dụ: book.getCategory().getName()
//
//}



package com.example.Library_Management_System.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Data
@Builder
@Table(name = "books")
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true, nullable = false)
    String title;

    @Column(nullable = false)
    String author;

    Integer publicationYear;

    @Column(nullable = false)
    @Builder.Default
    Integer quantity = 0;

    @Column(name = "category_id")
    Long categoryId; // ĐÃ SỬA: Dùng Long categoryId thay vì Category entity
}