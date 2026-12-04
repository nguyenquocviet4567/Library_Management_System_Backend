package com.example.Library_Management_System.mapper;

import com.example.Library_Management_System.dto.request.AdminUserUpdateRequest;
import com.example.Library_Management_System.dto.request.UserCreationRequest;
import com.example.Library_Management_System.dto.request.UserUpdationRequest;
import com.example.Library_Management_System.dto.response.UserResponse;
import com.example.Library_Management_System.domain.entity.User;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring"
        ,nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
        // nếu client không cập nhật gì mà nhấn cập nhật nó sẽ bỏ qua => giữ nguyên dữ liệu cũ
        // nếu k có nó, khi client không nhập gì mà cập nhật nó sẽ lưu null cho các thuộc tính
)
public interface UserMapper {

    User toUser(UserCreationRequest request);

    @Condition
    default boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    // ĐÃ XÓA @Mapping(target = "password", ignore = true) BÌ UserUpdationRequest ĐÃ BỎ FIELD password
    void updateUser(@MappingTarget User user, UserUpdationRequest request);

    // GIỮ NGUYÊN vì AdminUserUpdateRequest vẫn chứa trường password
    @Mapping(target = "password", ignore = true)
    void updateUserByAdmin(@MappingTarget User user, AdminUserUpdateRequest request);

    @Mapping(target = "roles", ignore = true)
    UserResponse toUserResponse(User user);
}