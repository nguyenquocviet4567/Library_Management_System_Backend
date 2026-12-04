package com.example.Library_Management_System.mapper;

import com.example.Library_Management_System.dto.request.CategoryCreationRequest;
import com.example.Library_Management_System.dto.request.CategoryUpdationRequest;
import com.example.Library_Management_System.dto.response.CategoryResponse;
import com.example.Library_Management_System.domain.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring"
        ,nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
        // nếu client không cập nhật gì mà nhấn cập nhật nó sẽ bỏ qua => giữ nguyên dữ liệu cũ
        // nếu k có nó, khi client không nhập gì mà cập nhật nó sẽ lưu null cho các thuộc tính
)
public interface CategoryMapper {
    Category toCategory(CategoryCreationRequest category);

    void updateCategory(@MappingTarget Category category, CategoryUpdationRequest request);

    CategoryResponse toCategoryResponse(Category category);
}
