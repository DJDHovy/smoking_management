package com.example.loginprt.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 이메일 인증 코드 저장 테이블
 * - 이메일 주소와 인증 코드의 해시, 만료 시각, 사용 여부 등을 저장
 */
@Entity
@Table(name = "email_verification")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 인증 대상 이메일 */
    @Column(nullable = false)
    private String email;

    /** 인증 코드의 해시값 (보안을 위해 원문이 아닌 해시로 저장) */
    @Column(name = "code_hash", nullable = false)
    private String codeHash;

    /** 만료 시각 */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /** 사용 여부 (이미 사용된 인증 코드인지 여부) */
    @Column(nullable = false)
    private boolean used = false;

    /** 생성 시각 */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
