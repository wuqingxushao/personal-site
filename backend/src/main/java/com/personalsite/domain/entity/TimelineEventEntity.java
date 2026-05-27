package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("timeline_events")
public class TimelineEventEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String kind;
    private String startLabel;
    private String endLabel;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    @TableLogic
    private Integer deleted;
}
