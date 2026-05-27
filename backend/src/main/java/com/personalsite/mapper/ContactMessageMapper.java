package com.personalsite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.personalsite.domain.entity.ContactMessageEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ContactMessageMapper extends BaseMapper<ContactMessageEntity> {
}
