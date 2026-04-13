package com.elder.health.dto.volunteer;

import lombok.Data;

@Data
public class VolunteerListItemDTO {
    private Long id;
    private String name;
    private String phone;
    private String avatar;
    private String status;
    private String reviewStatus;
    private String serviceArea;
    private Long totalServiceHours;
    private Integer completedTasks;
    private Double avgRating;
}