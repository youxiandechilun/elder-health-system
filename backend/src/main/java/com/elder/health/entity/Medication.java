package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("medication")
public class Medication {
    @TableId(type = IdType.AUTO) private Long id;
    private Long userId;
    private String name;
    private String dose;
    private String frequency;
    private String timeSlot;
    private String note;
    private Integer status;
    private LocalDateTime createdAt;
}
