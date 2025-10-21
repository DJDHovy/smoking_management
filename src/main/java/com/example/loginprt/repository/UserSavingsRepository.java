package com.example.loginprt.repository;

// [추가] user_savings JPA 레포지토리

import com.example.loginprt.models.UserSavings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSavingsRepository extends JpaRepository<UserSavings, Long> {
}
