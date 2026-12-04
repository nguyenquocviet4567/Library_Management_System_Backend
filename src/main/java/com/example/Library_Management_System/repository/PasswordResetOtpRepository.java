package com.example.Library_Management_System.repository;

import com.example.Library_Management_System.domain.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {
    Optional<PasswordResetOtp> findTopByEmailOrderByIdDesc(String email);
    void deleteByEmail(String email);
}
