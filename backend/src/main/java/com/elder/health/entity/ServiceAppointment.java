package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @TableName("service_appointment")
public class ServiceAppointment {
    @TableId(type = IdType.AUTO) private Long id;
    private Long serviceId;
    private Long userId;
    private Long elderId;
    private LocalDate apptDate;
    private String timePeriod;
    private String address;
    private String remark;
    private Long workerId;
    private String status;
    private Integer rating;
    private String review;
    private LocalDateTime createdAt;
}
