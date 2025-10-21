package com.example.loginprt.models;

// [추가] 마이페이지 - 절약 금액 캐시(스냅샷) 엔터티
// - PK = user_id (users.id와 동일 값)
// - 서비스에서 계산 후 업데이트(업서트)하는 용도
// - NULL 허용 컬럼(savings_won) 유지

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "user_savings")
public class UserSavings {

    @Id
    @Column(name = "user_id")
    private Long userId; // users.id

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId // [추가] 동일 PK 공유
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_user_savings_user"))
    private User user;

    @Column(name = "savings_won", precision = 18, scale = 2)
    private BigDecimal savingsWon; // 원 단위, NULL 허용

    @Column(name = "last_calculated_at")
    private LocalDateTime lastCalculatedAt; // 마지막 계산 시각

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
