package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("activity_contact_log")
public class ActivityContactLog {
    @TableId(type = IdType.AUTO) 
    private Long id;
    
    private Long activityId;
    private Long participantId;
    private String contactTarget;
    private String phone;
    private String contactType;
    private String result;
    private String remark;
    private Long operatorId;
    
    private LocalDateTime createdAt;
}