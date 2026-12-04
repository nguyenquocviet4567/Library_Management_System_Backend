package com.example.Library_Management_System.repository;

import com.example.Library_Management_System.domain.entity.BorrowOrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BorrowOrderDetailRepository extends JpaRepository<BorrowOrderDetail, Long> {
    // Kiểm tra chặn xóa Book nếu Book nằm trong BorrowOrder
    boolean existsByBookId(Long bookId);

    List<BorrowOrderDetail> findAllByOrderId(Long orderId);
}
