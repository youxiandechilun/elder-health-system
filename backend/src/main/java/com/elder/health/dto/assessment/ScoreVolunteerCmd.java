package com.elder.health.dto.assessment;

import lombok.Data;

@Data
public class ScoreVolunteerCmd {
    private Long periodId;
    private Long volunteerId;
    private Integer serviceQualityScore;
    private Integer punctualityScore;
    private Integer complaintPenalty;
    private Integer bonus;
    private String remark;
    private Long graderId;
}