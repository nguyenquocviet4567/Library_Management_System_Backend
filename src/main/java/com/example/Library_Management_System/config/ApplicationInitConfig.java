package com.example.Library_Management_System.config;

import com.example.Library_Management_System.domain.entity.User;
import com.example.Library_Management_System.domain.entity.Role;
import com.example.Library_Management_System.domain.entity.UserRole;
import com.example.Library_Management_System.repository.RoleRepository;
import com.example.Library_Management_System.repository.UserRepository;
import com.example.Library_Management_System.repository.UserRoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.Library_Management_System.enums.RoleEnum;
import java.util.HashSet;
import java.util.Set;

@Configuration
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ApplicationInitConfig {
    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;
    UserRoleRepository userRoleRepository;

    @NonFinal
    @Value("${admin.default-password:admin123}")
    String defaultAdminPassword;

    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository) {
        log.info("Init ApplicationRunner");
        return args -> {
            if(userRepository.findByUsername("admin").isEmpty()){

                // Khởi tạo hoặc lấy Role USER mặc định từ enum
                roleRepository.findByName(RoleEnum.USER.name()).orElseGet(
                        () -> roleRepository.save(Role.builder().name(RoleEnum.ADMIN.name()).build())
                );

                // Khởi tạo hoặc lấy Role ADMIN mặc định từ enum
                Role adminRole = roleRepository.findByName(RoleEnum.ADMIN.name()).orElseGet(
                        () -> roleRepository.save(Role.builder().name(RoleEnum.ADMIN.name()).build())
                );

                User admin = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode(defaultAdminPassword))
                        .fullName("admin")
                        .email("admin@library.com")
                        .phone("0336999999")
                        .build();
                User savedAdmin = userRepository.save(admin);

                // Gán quyền ADMIN vào bảng user_roles
                userRoleRepository.save(UserRole.builder()
                                    .userId(savedAdmin.getId())
                                    .roleId(adminRole.getId())
                                    .build());
                log.info("Admin account has been created");
            }
        };
    }
}
