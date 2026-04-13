package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("task_price_adjustment_history")
public class TaskPriceAdjustmentHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private BigDecimal oldAmount;
    private BigDecimal newAmount;
    private BigDecimal adjustmentDelta;
    private Long operatorId;
    private String operatorRole;
    private LocalDateTime adjustmentTime;
    private String reason;
    private LocalDateTime createdAt;
}