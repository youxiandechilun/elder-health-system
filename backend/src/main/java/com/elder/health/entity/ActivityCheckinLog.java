package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("activity_checkin_log")
public class ActivityCheckinLog {
    @TableId(type = IdType.AUTO) 
    private Long id;
    
    private Long activityId;
    private Long participantId;
    private String checkinMethod;
    private LocalDateTime checkinTime;
    private Integer isLate;
    private Long operatorId;
    
    private LocalDateTime createdAt;
}