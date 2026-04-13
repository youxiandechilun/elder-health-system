package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("elder_location")
public class ElderLocation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long elderId;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private LocalDateTime createdAt;
}
