package com.example.loginprt.controller;

import com.example.loginprt.service.EmailVerificationService;
import com.example.loginprt.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final EmailVerificationService emailVerificationService;
    private final UserService userService;

    // 1) 이메일 인증코드 요청
    @PostMapping("/request-email-code")
    public ResponseEntity<?> requestEmailCode(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("email is required");
        }
        emailVerificationService.requestCode(email);
        return ResponseEntity.ok("인증코드 발송 완료");
    }

    // 2) 이메일 인증코드 검증
    @PostMapping("/verify-email-code")
    public ResponseEntity<?> verifyEmailCode(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String code  = body.get("code");
        if (email == null || email.isBlank() || code == null || code.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("email and code are required");
        }

        boolean ok = emailVerificationService.verifyCode(email, code);
        if (ok) {
            // users 테이블에 email_verified=true 업데이트
            userService.markEmailVerified(email);
            return ResponseEntity.ok("인증 성공");
        } else {
            return ResponseEntity.badRequest().body("인증 실패");
        }
    }
}
