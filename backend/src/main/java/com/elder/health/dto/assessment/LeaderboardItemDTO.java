package com.elder.health.dto.assessment;

import lombok.Data;

@Data
public class LeaderboardItemDTO {
    private Long volunteerId;
    private String volunteerName;
    private Double score;
    private Long serviceHours;
    private Integer completedTasks;
    private Integer rank;
}