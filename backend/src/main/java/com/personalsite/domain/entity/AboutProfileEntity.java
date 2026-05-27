package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("about_profile")
public class AboutProfileEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String bio;
    private String resumeUrl;
    private Long avatarMediaId;
    private LocalDateTime updatedAt;
}
