package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task_complaint")
public class TaskComplaint {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Long elderId;
    private Long volunteerId;
    private String complaintType;
    private String content;
    private String proof;
    private String status;
    private String result;
    private String handleOpinion;
    private Long handledBy;
    private LocalDateTime handledAt;
    private LocalDateTime createdAt;
    
    // 非数据库字段，用于前端展示
    private String taskTitle;
    private String elderName;
    private String volunteerName;
    private String handlerName;
    private LocalDateTime serviceStartTime;
    private String elderPhone;
    private String volunteerPhone;
    private String serviceAddress;
}
