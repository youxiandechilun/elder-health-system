package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task_grab_attempt")
public class TaskGrabAttempt {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Long volunteerId;
    private LocalDateTime grabTime;
    private String result;
    private String reason;
    private LocalDateTime createdAt;
}
