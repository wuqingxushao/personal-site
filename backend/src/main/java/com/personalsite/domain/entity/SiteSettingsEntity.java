package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("site_settings")
public class SiteSettingsEntity {

    @TableId(type = IdType.INPUT)
    private Long id;
    private String name;
    private String tagline;
    private String email;
    private Integer available;
    private String socialJson;
    private String navModulesJson;
    private String themeJson;
    private String homeJson;
    private LocalDateTime updatedAt;
}
