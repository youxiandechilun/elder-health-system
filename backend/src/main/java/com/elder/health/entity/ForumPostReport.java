package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("forum_post_report")
public class ForumPostReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long postId;
    private Long reporterId;
    private String reason;
    private String detail;
    private String status;
    private Long reviewerId;
    private String reviewerRemark;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
}
