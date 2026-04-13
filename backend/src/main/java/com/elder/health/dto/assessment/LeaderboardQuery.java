package com.elder.health.dto.assessment;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LeaderboardQuery {
    private Long communityId;
    private Long periodId;
    private String metric; // hours, tasks, score
    private LocalDate startDate;
    private LocalDate endDate;
}