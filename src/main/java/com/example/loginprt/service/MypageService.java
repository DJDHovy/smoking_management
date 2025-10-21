package com.example.loginprt.service;

// [추가] 마이페이지 서비스
// - 프로필 upsert
// - 절약금액 계산 규칙 반영 (2015-01-01 이전 2,500원/갑, 이후 4,500원/갑)
// - 계산 결과를 user_savings 에 저장(업서트)

import com.example.loginprt.models.User;
import com.example.loginprt.models.UserProfile;
import com.example.loginprt.models.UserSavings;
import com.example.loginprt.repository.UserProfileRepository;
import com.example.loginprt.repository.UserRepository;
import com.example.loginprt.repository.UserSavingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MypageService {

    private final UserRepository userRepository;               // [추가]
    private final UserProfileRepository userProfileRepository; // [추가]
    private final UserSavingsRepository userSavingsRepository; // [추가]

    private static final LocalDate RULE_DATE = LocalDate.of(2015, 1, 1);
    private static final BigDecimal PRICE_BEFORE = new BigDecimal("2500"); // 20개비당
    private static final BigDecimal PRICE_AFTER  = new BigDecimal("4500"); // 20개비당
    private static final BigDecimal TWENTY       = new BigDecimal("20");

    /**
     * [추가] 프로필 업서트 (NULL 허용 컬럼 그대로 유지)
     * - userId 기준으로 존재하면 수정, 없으면 생성
     */
    @Transactional
    public UserProfile upsertProfile(Long userId,
                                     LocalDate smokingStartDate,
                                     LocalDate quitStartDate,
                                     BigDecimal avgCigsPerDay) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음: id=" + userId));

        UserProfile profile = userProfileRepository.findById(userId)
                .orElseGet(() -> UserProfile.builder()
                        .userId(user.getId())
                        .user(user)
                        .build());

        profile.setSmokingStartDate(smokingStartDate);
        profile.setQuitStartDate(quitStartDate);
        profile.setAvgCigsPerDay(avgCigsPerDay);

        return userProfileRepository.save(profile);
    }

    /**
     * [추가] 절약금액 계산 규칙
     * - quitStartDate/avgCigsPerDay 중 하나라도 NULL이면 결과 NULL
     * - days = max(0, today - quitStartDate)
     * - packsPerDay = avgCigsPerDay / 20
     * - pricePerPack = (quitStartDate < 2015-01-01 ? 2500 : 4500)
     * - savings = pricePerPack * packsPerDay * days
     */
    public BigDecimal computeSavings(UserProfile p) {
        if (p == null || p.getQuitStartDate() == null || p.getAvgCigsPerDay() == null) {
            return null;
        }

        LocalDate today = LocalDate.now();
        long days = Math.max(0, ChronoUnit.DAYS.between(p.getQuitStartDate(), today));

        BigDecimal pricePerPack = p.getQuitStartDate().isBefore(RULE_DATE) ? PRICE_BEFORE : PRICE_AFTER;
        BigDecimal packsPerDay = p.getAvgCigsPerDay().divide(TWENTY, 8, RoundingMode.HALF_UP);
        BigDecimal savings = pricePerPack
                .multiply(packsPerDay)
                .multiply(BigDecimal.valueOf(days))
                .setScale(2, RoundingMode.HALF_UP);

        return savings;
    }

    /**
     * [추가] 절약금액 계산 후 user_savings 에 업서트
     * - 결과 NULL이면 user_savings.savings_won = NULL 로 저장(요구사항 반영)
     */
    @Transactional
    public UserSavings recalcAndSaveSavings(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음: id=" + userId));

        // 프로필 조회(없으면 새로 만들지 않고 NULL 반환)
        Optional<UserProfile> profileOpt = userProfileRepository.findById(userId);
        BigDecimal savings = profileOpt.map(this::computeSavings).orElse(null);

        UserSavings entity = userSavingsRepository.findById(userId)
                .orElseGet(() -> UserSavings.builder()
                        .userId(user.getId())
                        .user(user)
                        .build());

        entity.setSavingsWon(savings); // NULL 허용
        entity.setLastCalculatedAt(LocalDateTime.now());

        return userSavingsRepository.save(entity);
    }

    /**
     * [추가] 현재 저장된 절약금액 조회(캐시 테이블 기준)
     */
    @Transactional(readOnly = true)
    public Optional<BigDecimal> getSavedSavings(Long userId) {
        return userSavingsRepository.findById(userId).map(UserSavings::getSavingsWon);
    }
}
