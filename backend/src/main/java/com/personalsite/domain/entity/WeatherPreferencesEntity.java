package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("weather_preferences")
public class WeatherPreferencesEntity {

    @TableId(type = IdType.INPUT)
    private Long id;
    private String mode;
    private String customWeather;
    private Double locationLat;
    private Double locationLon;
    private String locationLabel;
    private String backgroundIdsJson;
    private Integer fallbackEnabled;
    private Double fallbackLat;
    private Double fallbackLon;
    private String fallbackLabel;
    private LocalDateTime updatedAt;
}
