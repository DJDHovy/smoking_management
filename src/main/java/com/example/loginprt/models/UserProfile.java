package com.example.loginprt.models;

// [추가] 마이페이지 - 프로필 엔터티
// - PK = user_id (users.id와 동일 값을 사용)
// - 동일 PK를 FK로 매핑하기 위해 @MapsId 패턴 사용
// - smoking_start_date / quit_start_date / avg_cigs_per_day 는 NULL 허용

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "user_profile")
public class UserProfile {

    @Id
    @Column(name = "user_id")
    private Long userId; // users.id 값과 동일

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId // [추가] 동일 PK 공유
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_user_profile_user"))
    private User user;

    @Column(name = "smoking_start_date")
    private LocalDate smokingStartDate; // NULL 허용

    @Column(name = "quit_start_date")
    private LocalDate quitStartDate;    // NULL 허용

    @Column(name = "avg_cigs_per_day", precision = 5, scale = 2)
    private BigDecimal avgCigsPerDay;   // NULL 허용 (예: 15.50)

    // DB 기본값/트리거로 관리되는 타임스탬프라면 insert/update 제외
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;


    @Column(name = "personal_consent", nullable = false)
    private Boolean personalConsent;

    // [추가] 동의 시각(감사용)
    @Column(name = "personal_consent_at")
    private LocalDateTime personalConsentAt;

}
