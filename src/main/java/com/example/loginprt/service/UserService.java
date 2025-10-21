package com.example.loginprt.service;

import com.example.loginprt.dto.SignupRequestDTO;
import com.example.loginprt.models.User;
import com.example.loginprt.models.UserProfile;
import com.example.loginprt.repository.UserRepository;
import com.example.loginprt.repository.UserProfileRepository;
import com.example.loginprt.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /** 회원가입 */
    @Transactional
    public User registerUser(SignupRequestDTO request) {
        // 중복 이메일 체크
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다.");
        }
        // 개인정보 활용 동의 필수
        if (!request.isPersonalConsent()) {
            throw new IllegalArgumentException("개인정보 활용 동의가 필요합니다.");
        }

        // User 생성/저장
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user = userRepository.save(user);

        // 프로필 동의 기록
        // (UserProfile에 @Builder가 없다면 아래 주석 블록으로 교체)
        UserProfile profile = UserProfile.builder()
                .userId(user.getId())
                .user(user)
                .personalConsent(true)
                .personalConsentAt(LocalDateTime.now())
                .build();
        userProfileRepository.save(profile);

        /*
        // ← 만약 UserProfile에 @Builder가 없다면 이 블록을 사용하세요.
        UserProfile profile = new UserProfile();
        profile.setUserId(user.getId());
        profile.setUser(user);
        profile.setPersonalConsent(true);
        profile.setPersonalConsentAt(LocalDateTime.now());
        userProfileRepository.save(profile);
        */

        return user;
    }

    /** 이메일 인증 처리 */
    @Transactional
    public void markEmailVerified(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setEmailVerified(true);
            userRepository.save(user);
        });
    }

    /** 이메일로 사용자 조회 */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /** 계정 삭제 */
    @Transactional
    public boolean deleteAccountByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(u -> { userRepository.delete(u); return true; })
                .orElse(false);
    }

    /** JWT 발급 */
    public String createJwtFor(User user) {
        return jwtUtil.generateAccessToken(user.getId(), user.getEmail());
    }
}
