package com.elder.health.dto.assessment;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AssessmentPeriodDTO {
    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Long communityId;
    private Long createdBy;
}