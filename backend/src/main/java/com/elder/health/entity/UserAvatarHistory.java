package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_avatar_history")
public class UserAvatarHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String oldAvatar;
    private String newAvatar;
    private Long operatorId;
    private LocalDateTime createdAt;
}
