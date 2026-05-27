package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("skill_groups")
public class SkillGroupEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String category;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    @TableLogic
    private Integer deleted;
}
