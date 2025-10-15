package com.example.loginprt.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String path = req.getServletPath();

        // ✅ /api/auth/** (로그인, 구글 로그인 등) 엔드포인트는 무조건 통과
        if (path.startsWith("/api/auth/") || path.startsWith("/actuator/")) {
            chain.doFilter(req, res);
            return;
        }

        String authHeader = req.getHeader(HttpHeaders.AUTHORIZATION);

        // ✅ Authorization 헤더 없으면 그냥 패스 (익명 유저로 처리)
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        // ✅ JWT 파싱 및 유저 세팅
        String token = authHeader.substring(7);
        try {
            String subject = jwtUtil.extractSubject(token); // 토큰에서 사용자 식별자 추출
            var userDetails = userDetailsService.loadUserByUsername(subject);

            var auth = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities()
            );
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (JwtException | IllegalArgumentException e) {
            // 잘못된/만료된 토큰이면 인증 세팅 안 하고 그냥 통과
            // SecurityConfig에서 최종적으로 401 처리
        }

        chain.doFilter(req, res);
    }
}
