package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("address_access_log")
public class AddressAccessLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long elderId;
    private Long tokenId;
    private Long viewerId;
    private String viewerRole;
    private LocalDateTime viewTime;
    private String viewResult;
    private LocalDateTime expireTime;
    private LocalDateTime createdAt;
    
    // 非数据库字段，用于前端展示
    @TableField(exist = false)
    private String viewerName;
    @TableField(exist = false)
    private String elderName;
}
