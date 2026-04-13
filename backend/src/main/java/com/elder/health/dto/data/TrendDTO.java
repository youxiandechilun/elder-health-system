package com.elder.health.dto.data;

import lombok.Data;
import java.util.List;

@Data
public class TrendDTO {
    private List<TrendPoint> points;
    
    @Data
    public static class TrendPoint {
        private String date;
        private Long value;
    }
}