package com.example.Library_Management_System.mapper;

import com.example.Library_Management_System.dto.request.RoleRequest;
import com.example.Library_Management_System.dto.response.RoleResponse;
import com.example.Library_Management_System.domain.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    Role toRole(RoleRequest request);

    void updateRole(@MappingTarget Role role, RoleRequest request);

    RoleResponse toRoleResponse(Role role);
}
