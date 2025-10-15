package com.example.loginprt.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter @Setter
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    /**
     * jwt.secret 또는 JWT_SECRET / JWT_SECRET_BASE64 로 주입됨.
     * 비어있으면 JwtUtil이 임시키를 생성.
     */
    private String secret;
    private String issuer = "loginprt";
    private long   expireMinutes = 60 * 24; // 24h 기본
}