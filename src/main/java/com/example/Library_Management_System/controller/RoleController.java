package com.example.Library_Management_System.controller;

import com.example.Library_Management_System.dto.request.RoleRequest;
import com.example.Library_Management_System.dto.response.ApiResponse;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.dto.response.RoleResponse;
import com.example.Library_Management_System.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/roles")
@Tag(name = "Role", description = "Role Management APIs")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleController {

    RoleService roleService;

    @PostMapping
    @Operation(summary = "Tạo mới role")
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(@RequestBody @Valid RoleRequest request) {
        log.info("Controller: Create Role");
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<RoleResponse>builder()
                        .code(1000)
                        .result(roleService.create(request))
                        .build()
        );
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách roles")
    public ResponseEntity<ApiResponse<PageResponse<RoleResponse>>> getAllRoles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Controller: Get all Roles");
        return ResponseEntity.ok(
                ApiResponse.<PageResponse<RoleResponse>>builder()
                        .code(1000)
                        .result(roleService.getAll(page, size))
                        .build()
        );
    }

    @PutMapping("/{id}")
    @Operation(summary = "Sửa role bằng Id")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRole(
            @PathVariable("id") Long id,
            @RequestBody @Valid RoleRequest request
    ) {
        log.info("Controller: Update Role");
        return ResponseEntity.ok(
                ApiResponse.<RoleResponse>builder()
                        .code(1000)
                        .result(roleService.update(id, request)) // Đã gán kết quả trả về chuẩn xác
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa role bằng Id")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable("id") Long id) {
        log.info("Controller: Delete Role");
        roleService.delete(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(1000)
                        .message("Role deleted successfully")
                        .build()
        );
    }
}