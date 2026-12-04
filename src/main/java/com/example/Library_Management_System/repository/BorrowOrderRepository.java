package com.example.Library_Management_System.repository;

import com.example.Library_Management_System.domain.entity.BorrowOrder;
import com.example.Library_Management_System.enums.OrderStatus;
import com.example.Library_Management_System.dto.projection.BorrowOrderSummaryProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;

public interface BorrowOrderRepository extends JpaRepository<BorrowOrder, Long> {
    boolean existsByUserId(Long userId);

    List<BorrowOrder> findAllByStatus(OrderStatus status);

    List<BorrowOrder> findAllByUserIdAndStatusIn(Long userId, Collection<OrderStatus> statuses);

    // Kiểm tra user có đơn mượn nào(borrowOrder) có status nằm trong ds các status truyền vào
    boolean existsByUserIdAndStatusIn(Long userId, Collection<OrderStatus> statuses);

    List<BorrowOrder> findAllByUserId(Long userId);


    @Query("""
            SELECT o.id AS id,
                   o.dueDate AS dueDate,
                   o.returnDate AS returnDate,
                   o.borrowDate AS borrowDate,    
                   o.status AS orderStatus,
                   u.id AS userId,
                   u.fullName AS userFullName,
                   COALESCE(SUM(d.quantity), 0) AS totalBooks      
            FROM BorrowOrder o 
            LEFT JOIN User u ON o.userId = u.id
            LEFT JOIN BorrowOrderDetail d ON o.id = d.orderId      
            WHERE (:userId IS NULL OR o.userId = :userId) 
            AND (:status IS NULL OR o.status = :status)   
            GROUP BY o.id, o.borrowDate, o.dueDate, o.returnDate, o.status, u.id, u.fullName                                                        
    """)
    Page<BorrowOrderSummaryProjection> findAllOrdersSummary(
            @Param("userId") Long userId,
            @Param("status") OrderStatus status,
            Pageable pageable
    );

}
