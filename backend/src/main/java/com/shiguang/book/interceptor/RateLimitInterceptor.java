package com.shiguang.book.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 轻量级接口限流中间件（#50），面向 2C2G 单机环境防护高频登录、注册与图片上传。
 */
@Slf4j
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final long WINDOW_MS = 60_000L;
    private static final int LOGIN_LIMIT = 20;
    private static final int REGISTER_LIMIT = 10;
    private static final int UPLOAD_LIMIT = 30;

    private static final class WindowCounter {
        private long windowStart;
        private int count;
        private final long windowMs;

        WindowCounter(long windowStart, int count, long windowMs) {
            this.windowStart = windowStart;
            this.count = count;
            this.windowMs = windowMs;
        }
    }

    private final ConcurrentHashMap<String, WindowCounter> buckets = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        int limit = resolveLimit(uri);
        if (limit <= 0) {
            return true;
        }

        String ip = extractClientIp(request);
        String key = uri + ":" + ip;
        if (!allowRequest(key, limit, WINDOW_MS, System.currentTimeMillis())) {
            log.warn("触发接口限流: uri={}, ip={}", uri, ip);
            writeTooManyRequests(response);
            return false;
        }
        return true;
    }

    public boolean allowRequest(String bucketKey, int limit, long windowMs, long nowMillis) {
        final boolean[] allowed = {false};
        buckets.compute(bucketKey, (k, existing) -> {
            if (existing == null || nowMillis - existing.windowStart >= windowMs) {
                allowed[0] = true;
                return new WindowCounter(nowMillis, 1, windowMs);
            }
            if (existing.count < limit) {
                existing.count++;
                allowed[0] = true;
            }
            return existing;
        });
        return allowed[0];
    }

    @Scheduled(fixedRate = 300_000)
    public void cleanExpiredBuckets() {
        cleanExpiredBucketsAt(System.currentTimeMillis());
    }

    public void cleanExpiredBucketsAt(long nowMillis) {
        buckets.entrySet().removeIf(entry -> nowMillis - entry.getValue().windowStart >= entry.getValue().windowMs);
    }

    public int bucketCount() {
        return buckets.size();
    }

    private int resolveLimit(String uri) {
        if ("/api/auth/login".equals(uri)) {
            return LOGIN_LIMIT;
        }
        if ("/api/auth/register".equals(uri)) {
            return REGISTER_LIMIT;
        }
        if ("/api/upload".equals(uri)) {
            return UPLOAD_LIMIT;
        }
        return -1;
    }

    private String extractClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            String first = xff.split(",")[0].trim();
            if (!first.isEmpty() && !"unknown".equalsIgnoreCase(first)) {
                return first;
            }
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank() && !"unknown".equalsIgnoreCase(realIp)) {
            return realIp.trim();
        }
        String remote = request.getRemoteAddr();
        return remote == null || remote.isBlank() ? "unknown" : remote;
    }

    private void writeTooManyRequests(HttpServletResponse response) {
        try {
            response.setStatus(429);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\",\"data\":null}");
        } catch (Exception e) {
            log.warn("写入 429 限流响应失败", e);
        }
    }
}
