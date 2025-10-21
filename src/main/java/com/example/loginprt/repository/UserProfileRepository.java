package com.example.loginprt.repository;

// [추가] user_profile JPA 레포지토리

import com.example.loginprt.models.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    // 필요시 findByUser_Email(...) 같은 파생쿼리 추가 가능
}
