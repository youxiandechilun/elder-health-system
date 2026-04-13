package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("volunteer_time_ledger")
public class VolunteerTimeLedger {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long volunteerId;
    private Long taskId;
    private Integer minutes;
    private String monthKey;
    private String taskCategory;
    private LocalDateTime createdAt;
}
