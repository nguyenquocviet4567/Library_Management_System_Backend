package com.example.Library_Management_System.repository;

import com.example.Library_Management_System.domain.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    List<UserRole> findByUserId(Long userId);
    List<UserRole> findByUserIdIn(Collection<Long> userIds);

    void deleteAllByUserId(Long userId);

    // Kiểm tra xem roleId có tồn tại trong bảng user_roles không
    boolean existsByRoleId(Long roleId);
}
