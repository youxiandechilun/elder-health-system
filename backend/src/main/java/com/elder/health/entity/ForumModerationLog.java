package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("forum_moderation_log")
public class ForumModerationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long postId;
    private String action;
    private Long operatorId;
    private String beforeJson;
    private String afterJson;
    private String remark;
    private LocalDateTime createdAt;
}
