package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @TableName("medical_record")
public class MedicalRecord {
    @TableId(type = IdType.AUTO) private Long id;
    private Long userId;
    private String title;
    private String recordType;
    private LocalDate recordDate;
    private String note;
    private String imageUrl;
    private LocalDate reviewDate;
    private LocalDateTime createdAt;
}
