package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("forum_post")
public class ForumPost {
    @TableId(type = IdType.AUTO) private Long id;
    private Long authorId;
    private Long channelId;
    private String title;
    private String content;
    private Integer imageCount;
    private Integer likes;
    private Integer commentCount;
    private Integer pinned;
    private Integer elite;
    private Integer status;
    private LocalDateTime createdAt;

    @TableField(exist = false) private String authorName;
    @TableField(exist = false) private String authorAvatar;
    @TableField(exist = false) private String channelName;
}
