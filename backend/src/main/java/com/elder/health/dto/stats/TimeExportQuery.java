package com.elder.health.dto.stats;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TimeExportQuery {
    private Long communityId;
    private Long volunteerId;
    private LocalDateTime start;
    private LocalDateTime end;
    private String format; // csv/excel
}