package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("health_bp")
public class HealthBp {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer systolic;
    private Integer diastolic;
    private LocalDateTime measureTime;
    private String aiStatus;
    private String aiAdvice;
    private LocalDateTime createdAt;
}
