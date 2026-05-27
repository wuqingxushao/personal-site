package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("posts")
public class PostEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String slug;
    private String title;
    private String excerpt;
    private String contentMd;
    private String contentHtml;
    private Integer readingMinutes;
    private Integer featured;
    private String status;
    private Integer viewCount;
    private Long coverMediaId;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
