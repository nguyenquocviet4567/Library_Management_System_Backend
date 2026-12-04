package com.example.Library_Management_System.repository;

import com.example.Library_Management_System.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // khai báo phương thức tìm user theo username
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id); // check trùng email khi update (bỏ qua chính nó)

    Optional<User> findByEmail(String email);
}
