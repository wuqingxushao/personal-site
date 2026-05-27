package com.personalsite.util;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonUtilsTest {

    @Test
    void readMap_parsesJsonObject() {
        Map<String, Object> map = JsonUtils.readMap("{\"demo\":\"#\",\"github\":\"#\"}");
        assertEquals("#", map.get("demo"));
        assertEquals("#", map.get("github"));
    }

    @Test
    void readMap_returnsEmptyForBlank() {
        assertTrue(JsonUtils.readMap(null).isEmpty());
        assertTrue(JsonUtils.readMap("").isEmpty());
    }
}
