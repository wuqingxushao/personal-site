package com.personalsite.service.weather;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PlaceLabelFormatterTest {

    @Test
    void convertsTraditionalToSimplifiedAndDropsCountryCode() {
        String label = PlaceLabelFormatter.join(
                java.util.List.of("嘉祥縣", "濟寧市", "山東", "CN")
        );
        assertThat(label).isEqualTo("嘉祥县 · 济宁市 · 山东");
    }
}
