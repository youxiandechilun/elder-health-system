package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @TableName("health_activity")
public class HealthActivity {
    @TableId(type = IdType.AUTO) private Long id;
    private Long userId;
    private String actType;
    private Integer duration;
    private LocalDate recordDate;
    private LocalDateTime createdAt;
}
