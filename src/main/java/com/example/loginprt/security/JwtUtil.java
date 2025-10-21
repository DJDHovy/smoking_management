package com.example.loginprt.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret:}")          // ← 기본값 비워두기 (플레이스홀더 에러 방지)
    private String secret;
    @Value("${jwt.issuer:loginprt}")
    private String issuer;
    @Value("${jwt.expire-minutes:1440}")
    private long expireMinutes;

    private SecretKey key;

    @PostConstruct
    void init() {
        this.key = deriveKeySafe(secret);
    }

    private SecretKey deriveKeySafe(String secret) {
        byte[] material;

        if (secret == null || secret.isBlank()) {
            log.warn("[JWT] No secret provided. Generating EPHEMERAL dev key (tokens reset on restart).");
            return Keys.secretKeyFor(SignatureAlgorithm.HS256);
        }

        // 1) Base64 시도
        try {
            material = Decoders.BASE64.decode(secret);
        } catch (Exception ignore) {
            // 2) 일반 문자열
            material = secret.getBytes(StandardCharsets.UTF_8);
        }

        // 3) 최소 길이(32바이트) 보정
        if (material.length < 32) {
            log.warn("[JWT] Secret too short ({} bytes). Strengthening with SHA-256 digest.", material.length);
            try {
                material = MessageDigest.getInstance("SHA-256").digest(material);
            } catch (Exception e) {
                log.error("[JWT] SHA-256 not available, falling back to random HS256 key.", e);
                return Keys.secretKeyFor(SignatureAlgorithm.HS256);
            }
        }

        return Keys.hmacShaKeyFor(material);
    }

    public String generateToken(String subject, Map<String,Object> claims) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(expireMinutes * 60);
        return Jwts.builder()
                .setSubject(subject)
                .setIssuer(issuer)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .addClaims(claims)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Jws<Claims> parse(String bearerOrToken) {
        String token = stripBearer(bearerOrToken);
        return Jwts.parserBuilder()
                .requireIssuer(issuer)
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }

    public boolean validate(String bearerOrToken) {
        try {
            parse(bearerOrToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("[JWT] Invalid token: {}", e.getMessage());
            return false;
        }
    }

    private String stripBearer(String s) {
        if (s == null) return "";
        String t = s.trim();
        return (t.regionMatches(true, 0, "Bearer ", 0, 7)) ? t.substring(7).trim() : t;
    }

    // ====== ⬇⬇ 기존 호출부 호환 메서드 2개 (클래스 '안'에 있어야 함) ⬇⬇ ======
    public String extractSubject(String bearerOrToken) {
        return parse(bearerOrToken).getBody().getSubject();
    }

    /** 기존 호출부 호환: id→subject, email→claim */
    public String generateAccessToken(Long userId, String email) {
        return generateToken(String.valueOf(userId), Map.of("email", email));
    }
    // ====== ⬆⬆ 여기까지가 클래스 내부. 마지막 닫는 중괄호 '}'는 한 번만. ⬆⬆ ======
}
