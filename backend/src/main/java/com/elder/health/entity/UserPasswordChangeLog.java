package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_password_change_log")
public class UserPasswordChangeLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long operatorId;
    private String channel;
    private Integer success;
    private String failReason;
    private String ip;
    private String userAgent;
    private LocalDateTime createdAt;
}
