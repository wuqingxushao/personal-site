package com.personalsite.util;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class TextEncodingRepairTest {

    @Test
    void repairsUtf8MisreadAsLatin1() {
        String original = "你的名字";
        String garbled = new String(original.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
        assertThat(TextEncodingRepair.repairUtf8Mojibake(garbled)).isEqualTo(original);
    }

    @Test
    void leavesValidUtf8Unchanged() {
        String text = "构建工具 · 记录思考";
        assertThat(TextEncodingRepair.repairUtf8Mojibake(text)).isEqualTo(text);
    }
}
