package com.elder.health.dto.activity;

import lombok.Data;

@Data
public class ContactResultCmd {
    private Long activityId;
    private Long participantId;
    private String contactTarget;
    private String phone;
    private String contactType;
    private String result;
    private String remark;
    private Long operatorId;
}