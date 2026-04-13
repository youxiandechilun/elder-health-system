package com.elder.health.dto.stats;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TimeDetailQuery {
    private Long communityId;
    private Long volunteerId;
    private LocalDateTime start;
    private LocalDateTime end;
    private Integer pageNo = 1;
    private Integer pageSize = 10;
}