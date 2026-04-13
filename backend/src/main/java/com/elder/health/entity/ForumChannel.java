package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("forum_channel")
public class ForumChannel {
    @TableId(type = IdType.AUTO) private Long id;
    private String name;
    private String icon;
    private String description;
    private Integer memberCount;
    private Integer postCount;
    private Integer hot;
    private LocalDateTime createdAt;
}
