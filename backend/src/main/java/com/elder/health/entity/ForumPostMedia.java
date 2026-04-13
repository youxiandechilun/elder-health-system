package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("forum_post_media")
public class ForumPostMedia {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long postId;
    private String mediaUrl;
    private String mediaType;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
