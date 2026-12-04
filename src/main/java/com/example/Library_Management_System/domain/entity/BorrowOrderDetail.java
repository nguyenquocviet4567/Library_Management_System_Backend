//package com.example.Library_Management_System.domain.entity;
//
//import jakarta.persistence.*;
//import lombok.*;
//import lombok.experimental.FieldDefaults;
//
//@Entity
//@Data
//@Builder
//@Table(name = "borrow_order_details")
//@NoArgsConstructor
//@AllArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE)
//public class BorrowOrderDetail {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    Long id;
//
//    @ManyToOne
//    @JoinColumn(name = "order_id")
//    BorrowOrder borrowOrder;
//
//    @ManyToOne
//    @JoinColumn(name = "book_id")
//    Book book;
//
//
//    @Column(nullable = false)
//    Integer quantity;
//}


package com.example.Library_Management_System.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Data
@Builder
@Table(name = "borrow_order_details")
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BorrowOrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "order_id", nullable = false)
    Long orderId; // ĐÃ SỬA: Dùng orderId thay cho BorrowOrder entity

    @Column(name = "book_id", nullable = false)
    Long bookId; // ĐÃ SỬA: Dùng bookId thay cho Book entity

    @Column(nullable = false)
    Integer quantity;
}
