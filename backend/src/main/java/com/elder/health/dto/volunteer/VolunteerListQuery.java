package com.elder.health.dto.volunteer;

import lombok.Data;

@Data
public class VolunteerListQuery {
    private String keyword;
    private String status;
    private String reviewStatus;
    private Integer pageNo = 1;
    private Integer pageSize = 10;
}