package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String uid;
    private String username;
    private String password;
    private String name;
    private String avatar;
    private String gender;
    private LocalDate dob;
    private String phone;
    private BigDecimal height;
    private BigDecimal weight;
    private String backgroundColor;
    private String lifeStatus;
    private String statusNote;
    private String role;
    private Integer verified;
    private String realName;
    private String idCard;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 社区端功能扩展字段
    private Long communityId;
    private String communityName;
    private String building;
    private String unit;
    private String room;
    private String emergencyContact;
    private String emergencyPhone;
}
