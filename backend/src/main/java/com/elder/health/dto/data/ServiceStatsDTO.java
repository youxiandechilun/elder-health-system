package com.elder.health.dto.data;

import lombok.Data;

@Data
public class ServiceStatsDTO {
    private Long elderCount;
    private Long volunteerCount;
    private Long taskCount;
    private Double serviceHours;
    private Long paidTaskCount;
    private Long freeTaskCount;
}