package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("forum_message")
public class ForumMessage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long fromId;
    private String msgType;
    private String content;
    private Integer isRead;
    private LocalDateTime createdAt;
}
