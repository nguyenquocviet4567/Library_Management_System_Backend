package com.example.Library_Management_System.mapper;

import com.example.Library_Management_System.dto.request.BookCreationRequest;
import com.example.Library_Management_System.dto.request.BookUpdationRequest;
import com.example.Library_Management_System.dto.response.BookResponse;
import com.example.Library_Management_System.domain.entity.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring"
        ,nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
        // nếu client không cập nhật gì mà nhấn cập nhật nó sẽ bỏ qua => giữ nguyên dữ liệu cũ
        // nếu k có nó, khi client không nhập gì mà cập nhật nó sẽ lưu null cho các thuộc tính
)
public interface BookMapper {

    Book toBook(BookCreationRequest request);

    void updateBook(@MappingTarget Book book, BookUpdationRequest request);

    @Mapping(target = "categoryName", ignore = true)
    BookResponse toBookResponse(Book book);
}
