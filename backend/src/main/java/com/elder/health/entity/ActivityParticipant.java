package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("activity_participant")
public class ActivityParticipant {
    @TableId(type = IdType.AUTO) 
    private Long id;
    
    private Long activityId;
    private Long elderId;
    private Long familyId;
    private String registerSource;
    private String attendanceStatus;
    private LocalDateTime checkinTime;
    private String contactPhoneElder;
    private String contactPhoneFamily;
    private String lastContactResult;
    private LocalDateTime lastContactAt;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}