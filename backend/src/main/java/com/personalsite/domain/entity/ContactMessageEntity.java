package com.personalsite.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("contact_messages")
public class ContactMessageEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String email;
    private String subject;
    private String body;
    private String clientIp;
    private String status;
    private LocalDateTime createdAt;
}
