package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("health_glucose")
public class HealthGlucose {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String glucoseType;
    private BigDecimal value;
    private LocalDateTime measureTime;
    private String aiStatus;
    private String aiAdvice;
    private LocalDateTime createdAt;
}
