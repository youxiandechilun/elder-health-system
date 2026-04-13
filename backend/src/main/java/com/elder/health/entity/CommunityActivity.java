package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("community_activity")
public class CommunityActivity {
    @TableId(type = IdType.AUTO) 
    private Long id;
    
    private String title;
    private String category;
    private String content;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private Long communityId;
    private Integer capacity;
    private Integer lateThresholdMinutes;
    private String status;
    private Long createdBy;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
