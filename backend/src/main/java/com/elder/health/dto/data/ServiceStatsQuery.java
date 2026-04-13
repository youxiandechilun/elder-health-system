package com.elder.health.dto.data;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ServiceStatsQuery {
    private Long communityId;
    private String preset; // today/week/month
    private LocalDateTime start;
    private LocalDateTime end;
}