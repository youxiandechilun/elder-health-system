package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("medical_history")
public class MedicalHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String disease;
    private String sinceTime;
    private String status;
    private LocalDateTime createdAt;
}
