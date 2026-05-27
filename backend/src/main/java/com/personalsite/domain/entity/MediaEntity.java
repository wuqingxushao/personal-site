package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("media")
public class MediaEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String url;
    private String altText;
    private String mimeType;
    private Long fileSize;
    private LocalDateTime createdAt;
    @TableLogic
    private Integer deleted;
}
