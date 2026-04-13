package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("health_alert")
public class HealthAlert {
    @TableId(type = IdType.AUTO) private Long id;
    private Long elderId;
    private String level;
    private String alertType;
    private String message;
    private String status;
    private Long handlerId;
    private LocalDateTime handledAt;
    private LocalDateTime createdAt;
}
