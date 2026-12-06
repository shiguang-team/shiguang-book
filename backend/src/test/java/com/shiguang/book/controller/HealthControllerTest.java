package com.shiguang.book.controller;

import com.shiguang.book.common.Result;
import com.shiguang.book.service.TokenBlacklistService;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class HealthControllerTest {

    @Test
    void testHealthReturnsUpWhenDatabaseAvailable() throws Exception {
        DataSource ds = mock(DataSource.class);
        Connection conn = mock(Connection.class);
        Statement st = mock(Statement.class);
        when(ds.getConnection()).thenReturn(conn);
        when(conn.createStatement()).thenReturn(st);
        when(st.execute("SELECT 1")).thenReturn(true);

        TokenBlacklistService blacklist = new TokenBlacklistService();
        blacklist.blacklistToken("t1", System.currentTimeMillis() + 60_000);

        HealthController controller = new HealthController(ds, blacklist);
        Result<Map<String, Object>> res = controller.health();

        assertEquals(0, res.getCode());
        assertEquals("UP", res.getData().get("status"));
        assertEquals("UP", res.getData().get("database"));
        assertEquals(1, res.getData().get("tokenBlacklistSize"));
    }

    @Test
    void testHealthReturnsDegradedWhenDatabaseDown() throws Exception {
        DataSource ds = mock(DataSource.class);
        when(ds.getConnection()).thenThrow(new SQLException("connection refused"));

        HealthController controller = new HealthController(ds, new TokenBlacklistService());
        Result<Map<String, Object>> res = controller.health();

        assertEquals(0, res.getCode());
        assertEquals("DEGRADED", res.getData().get("status"));
        assertEquals("DOWN", res.getData().get("database"));
    }
}