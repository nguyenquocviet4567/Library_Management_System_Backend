package com.example.Library_Management_System.service;

import com.example.Library_Management_System.domain.entity.Role;
import com.example.Library_Management_System.domain.entity.UserRole;
import com.example.Library_Management_System.dto.response.UserResponse;
import com.example.Library_Management_System.repository.RoleRepository;
import com.example.Library_Management_System.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserRoleService {
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;

    // Nạp role cho 1 user response.
    // readOnly = true: transaction chỉ đọc, không ghi DB (nhanh hơn, an toàn hơn)
    @Transactional(readOnly = true)
    public UserResponse fill(UserResponse userResponse){
        // List.of(x) tạo danh sách chỉ có 1 phần tử.
        // Tái sử dụng fillAll để khỏi viết logic 2 lần.
        fillAll(List.of(userResponse));
        return userResponse;
    }

    // Nạp role cho nhiều user response
    // Collection<UserResponse> => Một tập hợp chứa các đối tượng UserResponse
    // responses => Tên biến nhận tập hợp được truyền vào
    @Transactional(readOnly = true)
    public void fillAll(Collection<UserResponse> responses){
        if(responses == null || responses.isEmpty()){
            return;
        }

        // lấy ra id của tất cả user trong danh sách
        // UserResponse::getId nghĩa là "với mỗi phần tử, gọi getId()"
        List<Long> userIds = responses.stream().map(UserResponse::getId).toList();


        // lấy toàn bộ dòng trong user_roles của các user đó.
        // SQL tương đương: SELECT * FROM user_roles WHERE user_id IN (1, 2, 3)
        // Kết quả ví dụ: (user 1, role 10), (user 1, role 11), (user 2, role 10)
        //
        // Rồi gom theo userId thành Map<userId, danh sách roleId>:
        //   { 1 -> [10, 11],  2 -> [10] }
        //
        // groupingBy(UserRole::getUserId, ...) : nhóm các dòng có cùng userId lại với nhau
        // mapping(UserRole::getRoleId, toList()): chuyển mỗi đối tượng UserRole thành giá trị roleId,
        // sau đó toList() gom các giá trị roleId đó thành một danh sách.
        Map<Long, List<Long>> roleIdsByUser = userRoleRepository.findByUserIdIn(userIds).stream().collect(
                Collectors.groupingBy(UserRole::getUserId, Collectors.mapping(UserRole::getRoleId, Collectors.toList()))
        );

        // gom tất cả roleId đã dùng thành 1 tập, loại trùng.
        // values() = các danh sách roleId: [[10, 11], [10]]
        // flatMap(List::stream) = "làm phẳng" thành 1 dòng: 10, 11, 10
        // toSet() = bỏ trùng: {10, 11}
        Set<Long> allRoleIds = roleIdsByUser.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toSet());


        // lấy các Role theo danh sách id ở trên.
        // SQL tương đương: SELECT * FROM roles WHERE id IN (10, 11)
        // Rồi đưa vào Map<roleId, Role> để tra cứu nhanh:
        //   { 10 -> Role(ADMIN), 11 -> Role(USER) }
        // Function.identity() nghĩa là "giá trị của map chính là phần tử đó" (Role giữ nguyên).
        Map<Long, Role> roleById = roleRepository.findAllById(allRoleIds).stream().collect(
                Collectors.toMap(Role::getId, Function.identity()));

        // với từng user, tra ra tên role rồi set vào response.
        for(UserResponse res: responses){
            res.setRoles(
                    // Lấy danh sách roleId của user này; nếu user không có role nào
                    // (không có trong map) thì dùng danh sách rỗng thay vì null.
                    roleIdsByUser.getOrDefault(res.getId(), List.of()).stream()
                            .map(roleById::get)
                            // Nếu roleId trỏ tới role đã bị xóa thì map.get trả null -> loại bỏ,
                            // tránh NullPointerException ở dòng sau.
                            .filter(Objects::nonNull)
                            // Role -> tên role (ví dụ "ADMIN")
                            .map(Role::getName)
                            // Gom thành Set<String>, ví dụ {"ADMIN", "USER"}
                            .collect(Collectors.toSet()));
        }
    }

    // Lấy tên các role của 1 user (dùng khi build scope/authorities cho JWT).
    @Transactional(readOnly = true)
    public Set<String> getRoleNames(Long userId){
        // Lấy các dòng user_roles của user, chỉ giữ lại roleId. Ví dụ [10, 11]
        List<Long> roleIds = userRoleRepository.findByUserId(userId).stream()
                .map(UserRole::getRoleId)
                .toList();

        // Tra bảng roles theo các id đó rồi lấy tên. Ví dụ {"ADMIN", "USER"}
        return roleRepository.findAllById(roleIds).stream().map(Role::getName)
                .collect(Collectors.toSet());
    }

    // Gán lại toàn bộ role cho user (xóa role cũ, lưu role mới)
    @Transactional
    public void assignRole(Long userId, Collection<Long> roleIds){
        // Xóa tất cả role cũ của user này
        userRoleRepository.deleteAllByUserId(userId);

        if(roleIds == null || roleIds.isEmpty()) return;

        // distinct(): bỏ roleId trùng (tránh lưu 2 dòng giống nhau)
        // map(...): mỗi roleId -> 1 đối tượng UserRole mới (chưa lưu) gồm userId và roleId
        userRoleRepository.saveAll(roleIds.stream().distinct()
                .map(rid -> UserRole.
                builder()
                .userId(userId)
                .roleId(rid)
                .build()).toList());
    }

    // Xóa toàn bộ liên kết role của user (gọi khi xóa user).
    @Transactional
    public void removeAllRoles(Long userId){
        userRoleRepository.deleteAllByUserId(userId);
    }
}
