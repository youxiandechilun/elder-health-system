package com.elder.health.dto.activity;

import lombok.Data;

@Data
public class CheckInCmd {
    private Long activityId;
    private Long participantId;
    private String checkinMethod;
    private Long operatorId;
}