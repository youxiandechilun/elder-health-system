package com.elder.health.dto.activity;

import lombok.Data;

@Data
public class AttendanceSummaryDTO {
    private Integer totalRegistered;
    private Integer checkedIn;
    private Integer late;
    private Integer absent;
    private Double attendanceRate;
}