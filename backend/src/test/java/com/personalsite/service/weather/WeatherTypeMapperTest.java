package com.personalsite.service.weather;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WeatherTypeMapperTest {

    @Test
    void mapsWmoCodesToSiteWeatherTypes() {
        assertThat(WeatherTypeMapper.fromWmoCode(0)).isEqualTo("clear");
        assertThat(WeatherTypeMapper.fromWmoCode(3)).isEqualTo("clear");
        assertThat(WeatherTypeMapper.fromWmoCode(45)).isEqualTo("fog");
        assertThat(WeatherTypeMapper.fromWmoCode(71)).isEqualTo("snow");
        assertThat(WeatherTypeMapper.fromWmoCode(80)).isEqualTo("rain");
        assertThat(WeatherTypeMapper.fromWmoCode(95)).isEqualTo("rain");
        assertThat(WeatherTypeMapper.fromWmoCode(999)).isEqualTo("fog");
    }
}
