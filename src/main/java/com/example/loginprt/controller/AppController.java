package com.example.loginprt.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * [추가] /app 하위의 보호 페이지(백엔드만, 프론트 미연동)
 * - 세션(JSESSIONID) 기반으로 보호
 * - 세션에 userEmail이 없으면 401 반환 → 로그아웃 후 접근 차단 확인 가능
 */
@RestController
@RequestMapping("/app")
@RequiredArgsConstructor
public class AppController {

    /**
     * [추가] 홈(예시) — 세션 없으면 401, 있으면 200
     * GET /app/home
     */
    @GetMapping("/homeeee")
    public ResponseEntity<?> home(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(401).body(Map.of(
                    "authenticated", false,
                    "message", "로그인이 필요합니다."
            ));
        }
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return ResponseEntity.status(401).body(Map.of(
                    "authenticated", false,
                    "message", "세션이 없습니다."
            ));
        }
        return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "page", "app/home",
                "userEmail", email,
                "message", "세션이 유효하므로 홈 진입 가능"
        ));
    }
}
