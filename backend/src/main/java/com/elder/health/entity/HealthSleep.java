package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data @TableName("health_sleep")
public class HealthSleep {
    @TableId(type = IdType.AUTO) private Long id;
    private Long userId;
    private LocalTime bedTime;
    private LocalTime wakeTime;
    private BigDecimal duration;
    private String quality;
    private LocalDate recordDate;
    private LocalDateTime createdAt;
}
