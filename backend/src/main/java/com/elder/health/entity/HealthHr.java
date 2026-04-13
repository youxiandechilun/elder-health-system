package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;

@Data @TableName("health_hr")
public class HealthHr {
    @TableId(type = IdType.AUTO) private Long id;
    private Long userId;
    private Integer value;
    private LocalDateTime measureTime;
    private String aiStatus;
    private String aiAdvice;
    private LocalDateTime createdAt;
}
