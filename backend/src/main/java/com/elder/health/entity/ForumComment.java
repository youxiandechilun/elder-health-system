package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("forum_comment")
public class ForumComment {
    @TableId(type = IdType.AUTO) private Long id;
    private Long postId;
    private Long authorId;
    private String content;
    private Long replyTo;
    private Integer likes;
    private Integer status;
    private LocalDateTime createdAt;
    @TableField(exist = false) private String authorName;
    @TableField(exist = false) private String authorAvatar;
}
