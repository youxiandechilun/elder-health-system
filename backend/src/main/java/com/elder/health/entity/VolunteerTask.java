package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @TableName("volunteer_task")
public class VolunteerTask {
    @TableId(type = IdType.AUTO) private Long id;
    private String title;
    private String detail;
    private Long elderId;
    private Long publisherId;
    private String publisherRole;
    private String category;
    private Integer expectedDurationMinutes;
    private LocalDateTime serviceStartTime;
    private LocalDateTime serviceEndTime;
    private LocalDateTime latestFinishAt;
    private Long addressId;
    private String fullAddress;
    private String displayMask;
    private String serviceAddress;
    private String compensationType;
    private BigDecimal commissionAmount;
    private String dispatchMode;
    private Long assignedVolunteerId;
    private LocalDateTime grabDeadline;
    private String status;
    private LocalDateTime checkinAt;
    private LocalDateTime finishAt;
    private String cancelReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @TableField(exist = false) private String elderName;
    @TableField(exist = false) private String volunteerName;
    @TableField(exist = false) private String publisherName;
}
