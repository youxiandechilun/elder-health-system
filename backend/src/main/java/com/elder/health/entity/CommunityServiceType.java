package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("community_service")
public class CommunityServiceType {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String svcKey;
    private String icon;
    private String name;
    private String description;
    private String price;
    private String duration;
    private Integer status;
    private LocalDateTime createdAt;
}
