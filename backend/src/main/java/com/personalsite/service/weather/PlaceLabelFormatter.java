package com.personalsite.service.weather;

import com.github.houbb.opencc4j.util.ZhConverterUtil;

import java.util.ArrayList;
import java.util.List;

/** 地名标签：统一为简体中文，不含国家代码。 */
public final class PlaceLabelFormatter {

    private PlaceLabelFormatter() {
    }

    public static String join(List<String> parts) {
        List<String> cleaned = new ArrayList<>();
        for (String part : parts) {
            if (part == null || part.isBlank()) {
                continue;
            }
            String value = part.trim();
            if (isCountryToken(value)) {
                continue;
            }
            cleaned.add(value);
        }
        if (cleaned.isEmpty()) {
            return "";
        }
        return toSimplified(String.join(" · ", cleaned));
    }

    public static String toSimplified(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return ZhConverterUtil.toSimple(text.trim());
    }

    private static boolean isCountryToken(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.matches("[A-Za-z]{2,3}")) {
            return true;
        }
        return "中国".equals(trimmed)
                || "中华人民共和国".equals(trimmed)
                || "中國".equals(trimmed)
                || "中華人民共和國".equals(trimmed);
    }
}
