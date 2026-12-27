package com.shiguang.book.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "shiguang-book-alpha-2026-secret-key-please-change-me");
        ReflectionTestUtils.setField(jwtUtil, "expireSeconds", 3600L);
        ReflectionTestUtils.setField(jwtUtil, "strictSecret", false);
    }

    @Test
    void testCreateAndParseRoundTrip() {
        String token = jwtUtil.create(1001L);
        assertNotNull(token);
        assertEquals(1001L, jwtUtil.parse(token));
        assertTrue(jwtUtil.getExpirationMillis(token) > System.currentTimeMillis());
    }

    @Test
    void testTamperedOrInvalidTokenReturnsNullAndZero() {
        String token = jwtUtil.create(1001L);
        assertNull(jwtUtil.parse(token + "tampered"));
        assertNull(jwtUtil.parse("not-a-jwt"));
        assertEquals(0L, jwtUtil.getExpirationMillis("not-a-jwt"));
    }

    @Test
    void testExpiredTokenReturnsNull() {
        ReflectionTestUtils.setField(jwtUtil, "expireSeconds", -10L);
        String expired = jwtUtil.create(1001L);
        assertNull(jwtUtil.parse(expired));
        assertEquals(0L, jwtUtil.getExpirationMillis(expired));
    }

    @Test
    void testIsWeakSecretDetectsDefaultAndShortSecrets() {
        assertTrue(jwtUtil.isWeakSecret(null));
        assertTrue(jwtUtil.isWeakSecret("short-key"));
        assertTrue(jwtUtil.isWeakSecret(JwtUtil.DEFAULT_DEV_SECRET));
        assertTrue(jwtUtil.isWeakSecret("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"));
        assertFalse(jwtUtil.isWeakSecret("SgBook#Prod!2026$CampusSecKey_9876543210"));
    }

    @Test
    void testStrictSecretThrowsOnWeakOrShortKeyAndPassesStrongKey() {
        ReflectionTestUtils.setField(jwtUtil, "strictSecret", true);
        assertThrows(IllegalStateException.class, () -> jwtUtil.validateSecretOnStartup());

        ReflectionTestUtils.setField(jwtUtil, "secret", "too-short");
        assertThrows(IllegalStateException.class, () -> jwtUtil.validateSecretOnStartup());

        ReflectionTestUtils.setField(jwtUtil, "secret", "SgBook#Prod!2026$CampusSecKey_9876543210");
        assertDoesNotThrow(() -> jwtUtil.validateSecretOnStartup());
    }
}
