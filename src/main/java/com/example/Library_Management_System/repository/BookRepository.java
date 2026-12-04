package com.example.Library_Management_System.repository;

import com.example.Library_Management_System.domain.entity.Book;
import com.example.Library_Management_System.dto.projection.BookSummaryProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsById(Long id);
    boolean existsByTitle(String title);
    boolean existsByCategoryId(Long categoryId);
    boolean existsByTitleAndIdNot(String title, Long id);


    // Trừ số lượng sách khi đơn mượn sách được APPROVED
    @Modifying
    @Query("UPDATE Book b set b.quantity = b.quantity - :qty WHERE b.id = :id AND b.quantity >= :qty")
    int deductStock(@Param("id") Long id, @Param("qty") Integer qty);

    // Cộng số lượng sách khi đơn mượn sách RETURN
    @Modifying
    @Query("UPDATE Book b set b.quantity = b.quantity + :qty WHERE b.id = :id")
    int addStock(@Param("id") Long id, @Param("qty") Integer qty);


    @Query("""
            SELECT b.id AS id,
                   b.title AS title,
                   b.author AS author,
                   c.id AS categoryId,
                   c.name AS categoryName,
                   b.quantity AS quantity,
                   b.publicationYear AS publicationYear
            FROM Book b LEFT JOIN Category c ON b.categoryId = c.id
            WHERE (:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                          OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:categoryId IS NULL OR b.categoryId = :categoryId)                                                   
    """)
    Page<BookSummaryProjection> searchBooks(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );
}
