package com.example.loginprt.repository; // [변경 권장] 'repostitory' → 'repository'

import com.example.loginprt.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * [원본/기본] JPA 리포지토리
 * - User 엔티티의 CRUD를 제공합니다.
 *
 * [추가] 이메일로 사용자 조회
 * - 아이디 찾기(lookup-id)에서 사용.
 * - Optional로 감싸 null 안전하게 처리합니다.
 * - DB에 이메일 UNIQUE 인덱스가 있으면 가장 깔끔합니다.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * [추가] 이메일로 사용자 조회
     * @param email 가입 이메일
     * @return Optional<User> (없으면 Optional.empty())
     */
    Optional<User> findByEmail(String email);
}
