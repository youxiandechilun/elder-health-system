package com.elder.health.dto.activity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivityQuery {
    private String category;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long communityId;
    private Integer pageNo;
    private Integer pageSize;
}