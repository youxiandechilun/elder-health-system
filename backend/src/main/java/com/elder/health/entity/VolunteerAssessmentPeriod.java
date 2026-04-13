package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("volunteer_assessment_period")
public class VolunteerAssessmentPeriod {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String periodCode;
    private String periodName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private Long communityId;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}