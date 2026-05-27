package com.personalsite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.personalsite.domain.entity.ApiRequestLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApiRequestLogMapper extends BaseMapper<ApiRequestLogEntity> {
}
