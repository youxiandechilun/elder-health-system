package com.elder.health.dto.assessment;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CreatePeriodCmd {
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long communityId;
    private Long createdBy;
}