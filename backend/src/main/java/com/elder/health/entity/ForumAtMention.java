package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("forum_at_mention")
public class ForumAtMention {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long postId;
    private Long commentId;
    private Long fromUserId;
    private Long toUserId;
    private String contentSnippet;
    private Integer isRead;
    private LocalDateTime createdAt;
}
