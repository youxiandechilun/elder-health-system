package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task_timeline")
public class TaskTimeline {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private String eventType;
    private Long operatorId;
    private String operatorRole;
    private LocalDateTime eventTime;
    private String statusBefore;
    private String statusAfter;
    private String remark;
    private LocalDateTime createdAt;
}
