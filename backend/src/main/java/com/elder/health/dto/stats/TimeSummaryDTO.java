package com.elder.health.dto.stats;

import lombok.Data;

@Data
public class TimeSummaryDTO {
    private Double totalHours;
    private Long totalMinutes;
    private Long totalCount;
    private Double avgMinutes;
    private Long volunteerCount;
}