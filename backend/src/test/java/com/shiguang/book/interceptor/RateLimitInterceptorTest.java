package com.shiguang.book.interceptor;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

public class RateLimitInterceptorTest {

    @Test
    void testAllowsWithinLimitAndBlocksOverflow() {
        RateLimitInterceptor limiter = new RateLimitInterceptor();
        long t0 = 1_000_000L;

        assertTrue(limiter.allowRequest("/api/auth/login:1.2.3.4", 3, 60_000L, t0));
        assertTrue(limiter.allowRequest("/api/auth/login:1.2.3.4", 3, 60_000L, t0 + 100));
        assertTrue(limiter.allowRequest("/api/auth/login:1.2.3.4", 3, 60_000L, t0 + 200));
        assertFalse(limiter.allowRequest("/api/auth/login:1.2.3.4", 3, 60_000L, t0 + 300));

        // 不同 IP 独立计数
        assertTrue(limiter.allowRequest("/api/auth/login:5.6.7.8", 3, 60_000L, t0 + 300));
    }

    @Test
    void testWindowRolloverAndCleanup() {
        RateLimitInterceptor limiter = new RateLimitInterceptor();
        long t0 = 2_000_000L;

        assertTrue(limiter.allowRequest("k1", 1, 60_000L, t0));
        assertFalse(limiter.allowRequest("k1", 1, 60_000L, t0 + 10_000));
        assertTrue(limiter.allowRequest("k1", 1, 60_000L, t0 + 60_001));

        limiter.cleanExpiredBucketsAt(t0 + 200_000);
        assertEquals(0, limiter.bucketCount());
    }

    @Test
    void testPreHandleBlocksExcessiveRegisterPostWith429() throws Exception {
        RateLimitInterceptor limiter = new RateLimitInterceptor();
        for (int i = 0; i < 10; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/auth/register");
            req.addHeader("X-Forwarded-For", "10.0.0.9, 10.0.0.1");
            MockHttpServletResponse resp = new MockHttpServletResponse();
            assertTrue(limiter.preHandle(req, resp, new Object()));
        }

        MockHttpServletRequest blockedReq = new MockHttpServletRequest("POST", "/api/auth/register");
        blockedReq.addHeader("X-Forwarded-For", "10.0.0.9");
        MockHttpServletResponse blockedResp = new MockHttpServletResponse();
        assertFalse(limiter.preHandle(blockedReq, blockedResp, new Object()));
        assertEquals(429, blockedResp.getStatus());
        assertTrue(blockedResp.getContentAsString().contains("请求过于频繁"));
    }

    @Test
    void testGetRequestsBypassRateLimiter() {
        RateLimitInterceptor limiter = new RateLimitInterceptor();
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/auth/login");
        MockHttpServletResponse resp = new MockHttpServletResponse();
        assertTrue(limiter.preHandle(req, resp, new Object()));
        assertEquals(0, limiter.bucketCount());
    }
}
