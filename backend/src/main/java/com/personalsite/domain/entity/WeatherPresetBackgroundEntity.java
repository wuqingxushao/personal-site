package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("weather_preset_backgrounds")
public class WeatherPresetBackgroundEntity {

    @TableId(type = IdType.INPUT)
    private String id;
    private String weatherType;
    private String presetId;
    private Long mediaId;
}
