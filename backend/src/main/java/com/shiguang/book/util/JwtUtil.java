package com.shiguang.book.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Locale;

@Slf4j
@Component
public class JwtUtil {

    public static final String DEFAULT_DEV_SECRET = "shiguang-book-alpha-2026-secret-key-please-change-me";

    @Value("${shiguang.jwt.secret}")
    private String secret;

    @Value("${shiguang.jwt.expire-seconds:7200}")
    private long expireSeconds;

    @Value("${shiguang.jwt.strict-secret:false}")
    private boolean strictSecret;

    @PostConstruct
    public void validateSecretOnStartup() {
        if (secret == null || secret.trim().getBytes(StandardCharsets.UTF_8).length < 32) {
            log.error("[SECURITY] JWT 密钥长度不足 32 字节，请立即通过 JWT_SECRET 环境变量注入高强度密钥！");
            if (strictSecret) {
                throw new IllegalStateException("JWT 密钥长度必须 >= 32 字节");
            }
            return;
        }
        if (isWeakSecret(secret)) {
            log.warn("[SECURITY] 当前正在使用默认/弱 JWT 密钥，生产环境请通过 JWT_SECRET 环境变量覆盖并开启 JWT_STRICT_SECRET=true");
            if (strictSecret) {
                throw new IllegalStateException("严格模式禁止使用默认或弱 JWT 密钥");
            }
        }
    }

    public boolean isWeakSecret(String value) {
        if (value == null) {
            return true;
        }
        String trimmed = value.trim();
        if (trimmed.getBytes(StandardCharsets.UTF_8).length < 32) {
            return true;
        }
        if (DEFAULT_DEV_SECRET.equals(trimmed)) {
            return true;
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        return lower.contains("change-me")
                || lower.contains("default")
                || trimmed.chars().distinct().count() < 8;
    }

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** 登录成功后签发 token，subject 放用户 id */
    public String create(Long userId) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expireSeconds * 1000L))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** 校验并解析用户 ID，失败返回 null */
    public Long parse(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return Long.valueOf(claims.getSubject());
        } catch (Exception e) {
            return null;
        }
    }

    /** 获取 token 的过期时间戳（毫秒），解析失败返回 0 */
    public long getExpirationMillis(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            Date exp = claims.getExpiration();
            return exp != null ? exp.getTime() : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }
}
