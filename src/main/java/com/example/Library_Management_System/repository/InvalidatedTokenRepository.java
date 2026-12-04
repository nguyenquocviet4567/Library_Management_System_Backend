package com.example.Library_Management_System.repository;

import com.example.Library_Management_System.domain.entity.InvalidatedToken;
import org.springframework.data.jpa.repository.JpaRepository;


public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, String> {
}
