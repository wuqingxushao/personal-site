package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("projects")
public class ProjectEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String slug;
    private String type;
    private String title;
    private String summary;
    private String bodyJson;
    private Integer year;
    private String role;
    private String status;
    private Integer featured;
    private Integer sortOrder;
    private Integer viewCount;
    private Long coverMediaId;
    private String linksJson;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
