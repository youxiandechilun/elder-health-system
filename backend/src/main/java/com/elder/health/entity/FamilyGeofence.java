package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("family_geofence")
public class FamilyGeofence {
    @TableId
    private Long elderId;
    private Integer radius;
    private BigDecimal centerLng;
    private BigDecimal centerLat;
    private LocalDateTime updatedAt;
}
