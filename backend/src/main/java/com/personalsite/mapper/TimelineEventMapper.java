package com.personalsite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.personalsite.domain.entity.TimelineEventEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TimelineEventMapper extends BaseMapper<TimelineEventEntity> {
}
