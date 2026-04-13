package com.elder.health.dto.volunteer;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class VolunteerProfileDTO {
    private Long id;
    private String name;
    private String phone;
    private String avatar;
    private String status;
    private String reviewStatus;
    private String idCard;
    private String certificateNumber;
    private String serviceArea;
    private String skills;
    private String introduction;
    private LocalDateTime joinedAt;
    private Long totalServiceHours;
    private Integer completedTasks;
    private Double avgRating;
}