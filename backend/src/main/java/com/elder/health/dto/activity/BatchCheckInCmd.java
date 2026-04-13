package com.elder.health.dto.activity;

import lombok.Data;
import java.util.List;

@Data
public class BatchCheckInCmd {
    private Long activityId;
    private List<Long> participantIds;
    private String checkinMethod;
    private Long operatorId;
}