package com.shiguang.book.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * 图片文件头魔数校验工具（Gamma #45），防止伪造扩展名绕过上传检查。
 */
public final class ImageMagicValidator {

    private ImageMagicValidator() {
    }

    public static boolean isValidImage(InputStream in, String ext) throws IOException {
        if (in == null || ext == null) {
            return false;
        }
        byte[] header = new byte[12];
        int read = readFully(in, header);
        if (read < 4) {
            return false;
        }
        return isValidHeader(header, read, ext.toLowerCase(Locale.ROOT));
    }

    public static boolean isValidHeader(byte[] header, int length, String ext) {
        if (header == null || ext == null) {
            return false;
        }
        String normalized = ext.toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "jpg", "jpeg" -> length >= 3
                    && (header[0] & 0xFF) == 0xFF
                    && (header[1] & 0xFF) == 0xD8
                    && (header[2] & 0xFF) == 0xFF;
            case "png" -> length >= 8
                    && (header[0] & 0xFF) == 0x89
                    && header[1] == 0x50
                    && header[2] == 0x4E
                    && header[3] == 0x47
                    && header[4] == 0x0D
                    && header[5] == 0x0A
                    && header[6] == 0x1A
                    && header[7] == 0x0A;
            case "webp" -> length >= 12
                    && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                    && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
            default -> false;
        };
    }

    private static int readFully(InputStream in, byte[] buf) throws IOException {
        int total = 0;
        while (total < buf.length) {
            int n = in.read(buf, total, buf.length - total);
            if (n <= 0) {
                break;
            }
            total += n;
        }
        return total;
    }
}
