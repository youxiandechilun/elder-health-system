package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("medication_checkin")
public class MedicationCheckin {
    @TableId(type = IdType.AUTO) private Long id;
    private Long medId;
    private Long userId;
    private LocalDateTime checkinTime;
    private String status;
    private LocalDateTime createdAt;
}
