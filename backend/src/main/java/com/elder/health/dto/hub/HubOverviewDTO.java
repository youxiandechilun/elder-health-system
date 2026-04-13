package com.elder.health.dto.hub;

import lombok.Data;

@Data
public class HubOverviewDTO {
    private Long totalVolunteers;
    private Long activeVolunteers;
    private Double totalServiceHours;
    private Long totalServiceCount;
    private Double avgSatisfaction;
    private Double completionRate;
    private Long pendingAssessmentCount;
    private Long openComplaintCount;
}