package com.shiguang.book.controller;

import com.shiguang.book.common.Result;
import com.shiguang.book.interceptor.RateLimitInterceptor;
import com.shiguang.book.service.TokenBlacklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 轻量级系统健康检查与运行水位监控端点（#40 / #45 / #50），无需引入 Actuator 以适配 2C2G 内存约束。
 */
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final DataSource dataSource;
    private final TokenBlacklistService tokenBlacklistService;

    @Autowired(required = false)
    private RateLimitInterceptor rateLimitInterceptor;

    @GetMapping
    public Result<Map<String, Object>> health() {
        boolean dbUp = false;
        try (Connection conn = dataSource.getConnection();
             Statement st = conn.createStatement()) {
            st.execute("SELECT 1");
            dbUp = true;
        } catch (Exception ignored) {
            dbUp = false;
        }

        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long maxMb = rt.maxMemory() / (1024 * 1024);
        long uptimeSeconds = ManagementFactory.getRuntimeMXBean().getUptime() / 1000L;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", dbUp ? "UP" : "DEGRADED");
        data.put("database", dbUp ? "UP" : "DOWN");
        data.put("version", "0.4.0");
        data.put("javaVersion", System.getProperty("java.version"));
        data.put("uptimeSeconds", uptimeSeconds);
        data.put("tokenBlacklistSize", tokenBlacklistService.size());
        data.put("rateLimitBucketSize", rateLimitInterceptor != null ? rateLimitInterceptor.bucketCount() : 0);
        data.put("jvmUsedMemoryMb", usedMb);
        data.put("jvmMaxMemoryMb", maxMb);
        return Result.ok(data);
    }
}
