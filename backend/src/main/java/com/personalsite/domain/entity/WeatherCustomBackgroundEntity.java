package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("weather_custom_backgrounds")
public class WeatherCustomBackgroundEntity {

    @TableId
    private String weatherType;
    private Long mediaId;
}
