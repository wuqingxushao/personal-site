package com.personalsite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.personalsite.domain.entity.WeatherPreferencesEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WeatherPreferencesMapper extends BaseMapper<WeatherPreferencesEntity> {
}
