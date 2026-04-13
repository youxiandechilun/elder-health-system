package com.elder.health.dto.stats;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TimeDetailDTO {
    private Long id;
    private String volunteerName;
    private String elderName;
    private String taskTitle;
    private Integer durationMinutes;
    private String serviceType;
    private LocalDateTime completedAt;
}