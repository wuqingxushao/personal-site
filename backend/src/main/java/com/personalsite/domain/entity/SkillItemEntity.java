package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("skill_items")
public class SkillItemEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long groupId;
    private String name;
    private Integer sortOrder;
    @TableLogic
    private Integer deleted;
}
