package com.shiguang.book.service;

import com.shiguang.book.common.BizException;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class IsbnServiceTest {

    private final IsbnService isbnService = new IsbnService();

    @Test
    void testLookupKnownIsbnWithHyphensReturnsMetadata() {
        Map<String, Object> res = isbnService.lookup("978-7-111-54493-7");
        assertEquals("9787111544937", res.get("isbn"));
        assertEquals(true, res.get("found"));
        assertEquals("深入理解计算机系统（原书第3版）", res.get("title"));
        assertEquals("教材", res.get("category"));
    }

    @Test
    void testLookupValidUnknownIsbnReturnsFoundFalse() {
        Map<String, Object> res = isbnService.lookup("9780306406157");
        assertEquals(true, res.get("valid"));
        assertEquals(false, res.get("found"));
    }

    @Test
    void testLookupValidIsbn10PassesCheckDigit() {
        Map<String, Object> res = isbnService.lookup("0-306-40615-2");
        assertEquals("0306406152", res.get("isbn"));
        assertEquals(true, res.get("valid"));
    }

    @Test
    void testLookupInvalidCheckDigitThrows400() {
        BizException ex = assertThrows(BizException.class, () -> isbnService.lookup("9787111544930"));
        assertEquals(400, ex.getCode());
    }

    @Test
    void testLookupEmptyThrows400() {
        BizException ex = assertThrows(BizException.class, () -> isbnService.lookup("  "));
        assertEquals(400, ex.getCode());
    }
}