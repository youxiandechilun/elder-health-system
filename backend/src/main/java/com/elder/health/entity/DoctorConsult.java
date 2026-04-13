package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @TableName("doctor_consult")
public class DoctorConsult {
    @TableId(type = IdType.AUTO) private Long id;
    private Long userId;
    private String deptType;
    private String question;
    private String reply;
    private Long doctorId;
    private Integer replied;
    private LocalDateTime repliedAt;
    private LocalDateTime createdAt;
}
