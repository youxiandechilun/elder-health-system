package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("volunteer_task_grab_log")
public class VolunteerTaskGrabLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Long volunteerId;
    private LocalDateTime grabTime;
    private String status;
    private String reason;
}
