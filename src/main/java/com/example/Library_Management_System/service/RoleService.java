package com.example.Library_Management_System.service;

import com.example.Library_Management_System.domain.entity.Role;
import com.example.Library_Management_System.dto.request.RoleRequest;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.dto.response.RoleResponse;
import com.example.Library_Management_System.exception.AppException;
import com.example.Library_Management_System.exception.ErrorCode;
import com.example.Library_Management_System.mapper.RoleMapper;
import com.example.Library_Management_System.repository.RoleRepository;
import com.example.Library_Management_System.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    private final UserRoleRepository userRoleRepository;

    @Transactional
    public RoleResponse create(RoleRequest request) {
        log.info("Service: Create role with name={}", request.getName());
        if (roleRepository.existsByName(request.getName())) {
            throw new AppException(ErrorCode.ROLE_EXISTED);
        }

        Role role = roleMapper.toRole(request);
        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

//    @Transactional(readOnly = true)
//    public List<RoleResponse> getAll() {
//        log.info("Service: Get all roles");
//        var roles = roleRepository.findAll();
//        return roles.stream().map(roleMapper::toRoleResponse).toList();
//        // roleMapper::toRoleResponse === role -> roleMapper.toRoleResponse(role)
//        //Lấy danh sách Role → chuyển từng Role thành RoleResponse → gom lại thành danh sách → trả về.
//    }

    @Transactional(readOnly = true)
    public PageResponse<RoleResponse> getAll(int page, int size) {
        log.info("Service: Fetch all roles");

        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").descending());
        Page<RoleResponse> pageData = roleRepository.findAll(pageable).map(roleMapper::toRoleResponse);

        return PageResponse.from(pageData, page, size);
    }

    @Transactional
    public void delete(Long id) {
        log.info("Service: Delete role with id={}", id);

        // Kiểm tra Role tồn tại không
        if (!roleRepository.existsById(id)) {
            throw new AppException(ErrorCode.ROLE_NOT_EXISTED);
        }

        // Kiểm tra xem có bản ghi nào trong bảng user_roles chứa roleId này không
        if (userRoleRepository.existsByRoleId(id)) {
            throw new AppException(ErrorCode.ROLE_IN_USER);
        }

        roleRepository.deleteById(id);
    }

    @Transactional
    public RoleResponse update(Long id, RoleRequest request) {
        log.info("Service: Update role with id={}, name={}", id, request.getName());

        // Kiểm tra xem Role có tồn tại không
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));

        // Nếu tên không đổi thì trả về luôn, không cần lưu lại
        if (role.getName().equals(request.getName())) {
            return roleMapper.toRoleResponse(role);
        }

        // Nếu đổi sang tên mới mà tên đó đã tồn tại ở Role khác -> báo lỗi
        if (roleRepository.existsByName(request.getName())) {
            throw new AppException(ErrorCode.ROLE_EXISTED);
        }

        // DÙNG MAPSTRUCT ĐỂ CẬP NHẬT THAY VÌ GÁN THỦ CÔNG
        roleMapper.updateRole(role, request);

        return roleMapper.toRoleResponse(roleRepository.save(role));
    }
}