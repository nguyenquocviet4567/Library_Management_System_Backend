package com.example.Library_Management_System.service;

import com.example.Library_Management_System.domain.entity.BorrowOrder;
import com.example.Library_Management_System.domain.entity.Role;
import com.example.Library_Management_System.domain.entity.User;
import com.example.Library_Management_System.domain.entity.UserRole;
import com.example.Library_Management_System.dto.request.AdminUserUpdateRequest;
import com.example.Library_Management_System.dto.request.ChangePasswordRequest;
import com.example.Library_Management_System.dto.request.UserCreationRequest;
import com.example.Library_Management_System.dto.request.UserUpdationRequest;
import com.example.Library_Management_System.dto.response.PageResponse;
import com.example.Library_Management_System.dto.response.UserResponse;
import com.example.Library_Management_System.enums.OrderStatus;
import com.example.Library_Management_System.enums.RoleEnum;
import com.example.Library_Management_System.exception.AppException;
import com.example.Library_Management_System.exception.ErrorCode;
import com.example.Library_Management_System.mapper.UserMapper;
import com.example.Library_Management_System.repository.BorrowOrderRepository;
import com.example.Library_Management_System.repository.RoleRepository;
import com.example.Library_Management_System.repository.UserRepository;
import com.example.Library_Management_System.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final BorrowOrderRepository borrowOrderRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRoleService userRoleService;

    // Tạo người dùng mới
    @Transactional
    public UserResponse createUser(UserCreationRequest request) {
        log.info("Service: Create user with username={}", request.getUsername());

        // 1. Kiểm tra username đã tồn tại chưa
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        // 2. Kiểm tra email đã tồn tại chưa
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.EMAIL_EXISTED);
        }

        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 3. Lưu User trước để sinh ID
        User savedUser = userRepository.save(user);

        // 4. Lấy hoặc khởi tạo Role mặc định (USER)
        Role userRole = roleRepository.findByName(RoleEnum.USER.name())
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name(RoleEnum.USER.name())
                                .build()
                ));

        // 5. Gán Role bằng cách lưu vào bảng trung gian user_roles
        userRoleRepository.save(UserRole.builder()
                .userId(savedUser.getId())
                .roleId(userRole.getId())
                .build());

        return userRoleService.fill(userMapper.toUserResponse(savedUser));
    }

    // Cập nhật thông tin cá nhân
    @Transactional
    public UserResponse updateMyProfile(UserUpdationRequest request) {
        var username = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Service: Update profile for username={}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));


        // Chỉ xử lý khi client có truyền lên và không đẻ chuỗi rỗng
        if(request.getEmail() != null && !request.getEmail().isBlank() && !request.getEmail().equals(user.getEmail())){
            // Kiểm tra email mới có bị trùng không
                if(userRepository.existsByEmailAndIdNot(request.getEmail(), user.getId())){
                    throw new AppException(ErrorCode.EMAIL_EXISTED);
                }
        }

        // Dùng Mapper để map các trường thông thường (fullName, phone, email mới hợp lệ...)
        userMapper.updateUser(user, request);

        // Lưu
        User savedUser = userRepository.save(user);

        // Trả về kết quả + role
        return userRoleService.fill(userMapper.toUserResponse(savedUser));
    }

    // ADMIN cập nhật thông tin người dùng
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public UserResponse updateUser(Long userId, AdminUserUpdateRequest request) {
        log.info("Service: Admin update user id={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // Chỉ xử lý khi client có truyền lên và không để chuỗi rỗng
        if (request.getEmail() != null && !request.getEmail().isBlank() && !request.getEmail().equals(user.getEmail())) {
            // Kiểm tra email mới có bị trùng không
            if(userRepository.existsByEmailAndIdNot(request.getEmail(), user.getId())){
                throw new AppException(ErrorCode.EMAIL_EXISTED);
            }
        }

        // Dùng Mapper để map các trường thông thường (fullName, phone, email mới hợp lệ...)
        userMapper.updateUserByAdmin(user, request);

        // Chỉ đổi Password nếu Admin nhập password mới
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getRoles() != null) {
            // Xóa hết role cũ trong bảng user_roles của user này
            userRoleRepository.deleteAllByUserId(userId);

            // Nếu truyền danh sách role mới -> lưu danh sách mới
            if (!request.getRoles().isEmpty()) {
                List<UserRole> userRoles = request.getRoles().stream()
                        .map(roleId -> UserRole.builder()
                                .userId(userId)
                                .roleId(roleId)
                                .build())
                        .toList();

                userRoleRepository.saveAll(userRoles);
            }
        }

        User savedUser = userRepository.save(user);

        return userRoleService.fill(userMapper.toUserResponse(savedUser));
    }

//    // ADMIN lấy danh sách người dùng
//    @PreAuthorize("hasRole('ADMIN')")
//    @Transactional(readOnly = true)
//    public List<UserResponse> findAllUsers() {
//        log.info("Service: Fetch all users");
//        return userRepository.findAll().stream()
//                .map(userMapper::toUserResponse)
//                .toList();
//    }


    // ADMIN lấy danh sách người dùng
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAll(int page, int size) {
        log.info("Service: Fetch all users");

        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").ascending());
        Page<UserResponse> pageData = userRepository.findAll(pageable).map(userMapper::toUserResponse);

        userRoleService.fillAll(pageData.getContent());   // nạp role cho cả trang

        return PageResponse.from(pageData, page, size);
    }

    // Lấy thông tin của chính người dùng (Admin/User)
    @Transactional(readOnly = true)
    public UserResponse myProfile() {
        var username = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Service: Fetch profile for username={}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        //  userRoleService.fill(): Truyền role của user vào và trả về UserResponse
        return userRoleService.fill(userMapper.toUserResponse(user));
    }

    // User tự xóa tài khoản của mình
    @PreAuthorize("hasRole('USER')")
    @Transactional
    public void deleteMyAccount() {
        var username = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Service: Delete account for username={}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        processBorrowOrderBeforeDeleteUser(user.getId());

        // Dọn dẹp bản ghi trong bảng user_roles
        userRoleRepository.deleteAllByUserId(user.getId());
        userRepository.delete(user);
    }

    // Admin xóa User bằng userId
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteUser(Long userId) {
        log.info("Service: Admin delete user id={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        processBorrowOrderBeforeDeleteUser(userId);

        // Dọn dẹp bản ghi trong bảng user_roles
        userRoleRepository.deleteAllByUserId(userId);
        userRepository.delete(user);
    }

    // Xử lý chuyển các userId có BorrowOrder status là REJECTED/RETURNED về null
    private void processBorrowOrderBeforeDeleteUser(Long userId) {
        checkBorrowOrderBeforeDelete(userId);

        List<OrderStatus> completedStatuses = List.of(
                OrderStatus.REJECTED,
                OrderStatus.RETURNED
        );

        List<BorrowOrder> completedBorrowOrders = borrowOrderRepository.findAllByUserIdAndStatusIn(userId, completedStatuses);

        // Gỡ liên kết bằng cách gán userId = null trực tiếp
        if (!completedBorrowOrders.isEmpty()) {
            completedBorrowOrders.forEach(borrowOrder -> borrowOrder.setUserId(null));
            borrowOrderRepository.saveAll(completedBorrowOrders);
        }
    }

    // Kiểm tra user xem có borrow order đang chờ/đang mượn hay không trước khi xóa
    private void checkBorrowOrderBeforeDelete(Long userId) {
        List<OrderStatus> uncompletedStatuses = List.of(
                OrderStatus.PENDING,
                OrderStatus.APPROVED
        );

        if (borrowOrderRepository.existsByUserIdAndStatusIn(userId, uncompletedStatuses)) {
            throw new AppException(ErrorCode.USER_HAS_BORROW_ORDER);
        }
    }

    // Đổi mật khẩu
    public void changePassword(ChangePasswordRequest request){
        var username = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Service: Change password for username={}", username);

        User user = userRepository.findByUsername(username).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // Kiểm tra mật khẩu cũ người dùng nhập vào có khớp trong DB không
        if(!passwordEncoder.matches(request.getOldPassword(), user.getPassword())){
            throw new AppException(ErrorCode.WRONG_OLD_PASSWORD);
        }

        // Cập nhật mật khẩu
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}