//package com.example.Library_Management_System.domain.entity;
//
//import jakarta.persistence.*;
//import lombok.*;
//import lombok.experimental.FieldDefaults;
//
//import java.util.Set;
//
//@Entity
//@Data
//@Builder
//@Table(name = "users")
//@NoArgsConstructor
//@AllArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE)
//public class User {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    Long id;
//
//    @Column(unique = true, nullable = false)
//    String username;
//
//    @Column(nullable = false)
//    String password;
//
//    @Column(nullable = false)
//    String fullName;
//
//    @Column(unique = true, nullable = false)
//    String email;
//
//    String phone;
//
//    // Chế độ nạp dữ liệu EAGER. Khi bạn truy vấn thông tin của User từ Database,
//    // Hibernate sẽ tự động JOIN và tải luôn danh sách các Role đi kèm vào bộ nhớ.
//    // (Trái ngược với LAZY - chỉ tải danh sách Role khi bạn gọi phương thức user.getRoles()).
//    @ManyToMany(fetch = FetchType.EAGER)
//    @JoinTable(
//            //name = "user_roles": Tên của bảng trung gian sẽ được tạo
//            name = "user_roles",
//            joinColumns = @JoinColumn(name = "user_id"), //Tên cột khóa ngoại trong bảng trung gian chỉ về bảng chính hiện tại (User).
//            inverseJoinColumns = @JoinColumn(name = "role_id")  //Tên cột khóa ngoại trong bảng trung gian chỉ về bảng đối ứng (Role).
//    )
//    // Việc dùng Set thay vì List giúp đảm bảo một người dùng không bao giờ bị gán trùng lặp cùng một quyền hai lần.
//    Set<Role> roles;
//}


package com.example.Library_Management_System.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Data
@Builder
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true, nullable = false)
    String username;

    @Column(nullable = false)
    String password;

    @Column(nullable = false)
    String fullName;

    @Column(unique = true, nullable = false)
    String email;

    String phone;

    // ĐÃ SỬA: Bỏ hoàn toàn @ManyToMany Set<Role> roles
}