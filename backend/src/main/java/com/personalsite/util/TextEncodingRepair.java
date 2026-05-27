package com.personalsite.util;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * 修复 UTF-8 字节被误按 ISO-8859-1 解码后产生的乱码（如 ä½ çåå­— → 你的名字）。
 */
public final class TextEncodingRepair {

    private static final Pattern CJK = Pattern.compile("\\p{Script=Han}");

    private TextEncodingRepair() {
    }

    public static String repairUtf8Mojibake(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        if (CJK.matcher(text).find()) {
            return text;
        }
        try {
            String recovered = new String(text.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
            if (recovered == null || recovered.isBlank() || recovered.equals(text)) {
                return text;
            }
            if (recovered.indexOf('\uFFFD') >= 0) {
                return text;
            }
            if (CJK.matcher(recovered).find()) {
                return recovered;
            }
            if (looksLikeJson(recovered) && !looksLikeJson(text)) {
                return recovered;
            }
        } catch (Exception ignored) {
            // keep original
        }
        return text;
    }

    private static boolean looksLikeJson(String value) {
        String trimmed = value.trim();
        return (trimmed.startsWith("{") && trimmed.endsWith("}"))
                || (trimmed.startsWith("[") && trimmed.endsWith("]"));
    }
}
