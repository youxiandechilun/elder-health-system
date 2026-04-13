package com.elder.health.dto.stats;

import lombok.Data;
import java.util.List;

@Data
public class TimeTrendDTO {
    private List<TrendPoint> points;
    
    @Data
    public static class TrendPoint {
        private String date;
        private Long minutes;
        private Double hours;
    }
}