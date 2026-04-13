package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_profile_change_log")
public class UserProfileChangeLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long operatorId;
    private String changeType;
    private String beforeJson;
    private String afterJson;
    private String remark;
    private LocalDateTime createdAt;
}
