package com.elder.health.dto.activity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivityDTO {
    private Long id;
    private String title;
    private String category;
    private String content;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private Long communityId;
    private Integer capacity;
    private Integer registeredCount;
    private String status;
    private LocalDateTime createdAt;
}