//package com.example.Library_Management_System.domain.entity;
//
//import com.example.Library_Management_System.enums.OrderStatus;
//import jakarta.persistence.*;
//import lombok.*;
//import lombok.experimental.FieldDefaults;
//
//import java.time.LocalDate;
//import java.util.List;
//
//@Entity
//@Data
//@Builder
//@Table(name = "borrow_orders")
//@NoArgsConstructor
//@AllArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE)
//public class BorrowOrder {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    Long id;
//
//    LocalDate borrowDate;
//    LocalDate dueDate;
//
//    @Column(nullable = true)
//    LocalDate returnDate;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    OrderStatus status;
//
////    @ManyToOne
////    @JoinColumn(name = "user_id", nullable = false)
////    User user;
//    @ManyToOne
//    @JoinColumn(name = "user_id", nullable = true)
//    User user;
//
//    // mappedBy = "borrowOrder" : Báo cho JPA biết: "Bảng borrow_orders không tự quản lý khóa ngoại.
//    // Hãy nhìn sang thuộc tính tên là borrowOrder bên trong class BorrowOrderDetail để biết khóa ngoại ở đâu."
//    // Điều này giúp JPA không tự động tạo ra một bảng trung gian không cần thiết.
//    // cascade = CascadeType.ALL: Khi bạn thao tác với BorrowOrder (Thêm, Sửa, Xóa),
//    // toàn bộ danh sách BorrowOrderDetail con đi kèm sẽ tự động được Thêm/Sửa/Xóa theo.
//    // Bạn không cần gọi lệnh lưu riêng cho từng dòng chi tiết.
//    // orphanRemoval = true: Nếu bạn xóa 1 phần tử ra khỏi danh sách orderDetails
//    // trong Java, JPA sẽ tự động chạy lệnh DELETE dòng tương ứng đó dưới CSDL MySQL
//    @OneToMany(mappedBy = "borrowOrder", cascade = CascadeType.ALL, orphanRemoval = true)
//    List<BorrowOrderDetail> orderDetails;
//}



package com.example.Library_Management_System.domain.entity;

import com.example.Library_Management_System.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.time.LocalDate;

@Entity
@Data
@Builder
@Table(name = "borrow_orders")
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BorrowOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    LocalDate borrowDate;
    LocalDate dueDate;

    @Column(nullable = true)
    LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    OrderStatus status;

    @Column(name = "user_id")
    Long userId; // ĐÃ SỬA: Dùng Long userId, bỏ hoàn toàn @ManyToOne User và @OneToMany orderDetails
}
