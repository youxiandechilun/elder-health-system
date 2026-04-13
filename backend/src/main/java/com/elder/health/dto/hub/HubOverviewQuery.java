package com.elder.health.dto.hub;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HubOverviewQuery {
    private Long communityId;
    private String rangeType; // 7d/30d/month/custom
    private LocalDateTime start;
    private LocalDateTime end;
    private Long volunteerId;
}