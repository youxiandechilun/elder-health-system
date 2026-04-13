package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@TableName("volunteer_assessment")
public class VolunteerAssessment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long volunteerId;
    private Long periodId;
    private Integer scoreTotal;
    private String dimensionsJson;
    private Long graderId;
    private String remark;
    private LocalDateTime archivedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private Map<String, Object> volunteerInfo;
    
    @TableField(exist = false)
    private Map<String, Object> graderInfo;
    
    @TableField(exist = false)
    private Map<String, Object> periodInfo;
}