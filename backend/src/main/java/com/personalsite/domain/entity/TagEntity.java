package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tags")
public class TagEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String type;
    private LocalDateTime createdAt;
    @TableLogic
    private Integer deleted;
}
