package com.shiguang.book.service;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

public class TokenBlacklistConcurrencyTest {

    @Test
    void testConcurrentBlacklistReadsWritesAndCleanupAreThreadSafe() throws Exception {
        TokenBlacklistService service = new TokenBlacklistService();
        int threads = 16;
        int perThread = 200;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            final int tid = t;
            futures.add(pool.submit(() -> {
                start.await();
                long exp = System.currentTimeMillis() + 60_000;
                for (int i = 0; i < perThread; i++) {
                    String token = "jwt-" + tid + "-" + i;
                    service.blacklistToken(token, exp);
                    assertTrue(service.isBlacklisted(token));
                    if (i % 50 == 0) {
                        service.cleanExpiredTokens();
                    }
                }
                return null;
            }));
        }

        start.countDown();
        for (Future<?> f : futures) {
            f.get();
        }
        pool.shutdown();

        assertEquals(threads * perThread, service.size());
    }
}