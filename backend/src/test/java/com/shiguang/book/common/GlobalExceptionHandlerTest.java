package com.shiguang.book.common;

import org.junit.jupiter.api.Test;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.junit.jupiter.api.Assertions.*;

public class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void testMaxUploadSizeExceededReturns400FriendlyMessage() {
        Result<Void> res = handler.handleMaxUpload(new MaxUploadSizeExceededException(2L * 1024 * 1024));
        assertEquals(400, res.getCode());
        assertTrue(res.getMessage().contains("2MB"));
    }

    @Test
    void testMissingParamAndTypeMismatchReturn400() {
        Result<Void> missing = handler.handleMissingParam(
                new MissingServletRequestParameterException("bookId", "Long"));
        assertEquals(400, missing.getCode());
        assertTrue(missing.getMessage().contains("bookId"));

        Result<Void> mismatch = handler.handleTypeMismatch(
                new MethodArgumentTypeMismatchException("abc", Long.class, "id", null, new NumberFormatException("abc")));
        assertEquals(400, mismatch.getCode());
        assertTrue(mismatch.getMessage().contains("id"));
    }

    @Test
    void testHttpMessageNotReadableReturns400() {
        Result<Void> res = handler.handleUnreadableBody(
                new HttpMessageNotReadableException("bad json", new MockHttpInputMessage(new byte[0])));
        assertEquals(400, res.getCode());
        assertEquals("请求体格式不正确", res.getMessage());
    }

    @Test
    void testBizExceptionPreservesCustomCode() {
        Result<Void> res = handler.handleBiz(new BizException(409, "状态冲突"));
        assertEquals(409, res.getCode());
        assertEquals("状态冲突", res.getMessage());
    }
}
