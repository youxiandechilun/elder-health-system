package com.elder.health.dto.activity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParticipantDTO {
    private Long id;
    private Long activityId;
    private Long elderId;
    private String elderName;
    private String elderPhone;
    private Long familyId;
    private String familyName;
    private String familyPhone;
    private String registerSource;
    private String attendanceStatus;
    private LocalDateTime checkinTime;
    private String lastContactResult;
    private LocalDateTime lastContactAt;
    private LocalDateTime registeredAt;
}