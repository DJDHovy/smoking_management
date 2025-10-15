package com.example.loginprt.controller;

import com.example.loginprt.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * [추가] 내 정보 조회/탈퇴 (세션 기반)
 * - SecurityConfig에서 /api/users/me 는 permitAll
 * - 여기서 세션 유무로 401/200 판별
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // [원본/추가] 내 정보 조회 (세션 없으면 401)
    @GetMapping("/me")
    public ResponseEntity<?> myProfile(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false, "message", "로그인 필요"));
        }
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false, "message", "세션 없음"));
        }
        return userService.findByEmail(email)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(Map.of(
                        "authenticated", true,
                        "email", u.getEmail(),
                        "nickname", u.getNickname()
                )))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message","사용자를 찾을 수 없습니다.")));
    }

    // ======================================================================
    // [추가] 회원탈퇴: DELETE /api/users/me
    // - 세션 없거나 userEmail 없으면 401
    // - 삭제 성공 시 세션 무효화 후 200
    // - 사용자 없음이면 404
    // ======================================================================
    @DeleteMapping("/me")
    public ResponseEntity<?> deleteMe(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(401).body(Map.of("deleted", false, "message", "로그인 필요"));
        }
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return ResponseEntity.status(401).body(Map.of("deleted", false, "message", "세션 없음"));
        }

        boolean deleted = userService.deleteAccountByEmail(email);
        if (!deleted) {
            return ResponseEntity.status(404).body(Map.of("deleted", false, "message", "사용자를 찾을 수 없습니다."));
        }

        session.invalidate(); // 세션 무효화
        return ResponseEntity.ok(Map.of("deleted", true, "message", "계정이 삭제되었습니다."));
    }
}
