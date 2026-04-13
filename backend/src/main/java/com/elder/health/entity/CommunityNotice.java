package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("community_notice")
public class CommunityNotice {
    @TableId(type = IdType.AUTO) private Long id;
    private String title;
    private String content;
    private String dept;
    private Long publisherId;
    private Integer status;
    private LocalDateTime createdAt;
}
