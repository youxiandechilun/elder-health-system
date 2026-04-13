package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("address_access_token")
public class AddressAccessToken {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long elderId;
    private String token;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private Long viewerId;
    private String viewerRole;
    private String accessReason;
    private Integer validDuration;
}
