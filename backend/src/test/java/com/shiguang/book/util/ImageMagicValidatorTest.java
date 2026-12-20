package com.shiguang.book.util;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class ImageMagicValidatorTest {

    @Test
    void testValidJpegPngAndWebpHeadersPass() throws Exception {
        byte[] jpeg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10};
        byte[] png = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
        byte[] webp = "RIFF\u0001\u0002\u0003\u0004WEBP".getBytes(StandardCharsets.ISO_8859_1);

        assertTrue(ImageMagicValidator.isValidImage(new ByteArrayInputStream(jpeg), "jpg"));
        assertTrue(ImageMagicValidator.isValidImage(new ByteArrayInputStream(jpeg), "JPEG"));
        assertTrue(ImageMagicValidator.isValidImage(new ByteArrayInputStream(png), "png"));
        assertTrue(ImageMagicValidator.isValidImage(new ByteArrayInputStream(webp), "webp"));
    }

    @Test
    void testDisguisedTextOrExeFileWithJpgExtensionFails() throws Exception {
        byte[] exe = "MZ\u0090\u0000fake-binary".getBytes(StandardCharsets.ISO_8859_1);
        byte[] html = "<html><script>alert(1)</script></html>".getBytes(StandardCharsets.UTF_8);

        assertFalse(ImageMagicValidator.isValidImage(new ByteArrayInputStream(exe), "jpg"));
        assertFalse(ImageMagicValidator.isValidImage(new ByteArrayInputStream(html), "png"));
    }

    @Test
    void testExtensionMismatchWithContentFails() throws Exception {
        byte[] png = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
        assertFalse(ImageMagicValidator.isValidImage(new ByteArrayInputStream(png), "jpg"));
        assertFalse(ImageMagicValidator.isValidImage(new ByteArrayInputStream(png), "webp"));
    }

    @Test
    void testEmptyOrTruncatedStreamFails() throws Exception {
        assertFalse(ImageMagicValidator.isValidImage(new ByteArrayInputStream(new byte[0]), "jpg"));
        assertFalse(ImageMagicValidator.isValidImage(new ByteArrayInputStream(new byte[]{(byte) 0xFF, (byte) 0xD8}), "jpg"));
    }
}
