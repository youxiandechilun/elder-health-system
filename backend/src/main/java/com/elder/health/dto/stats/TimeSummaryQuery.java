package com.elder.health.dto.stats;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TimeSummaryQuery {
    private Long communityId;
    private Long volunteerId;
    private LocalDateTime start;
    private LocalDateTime end;
    private String rangeType; // 7d/30d/month/custom
}