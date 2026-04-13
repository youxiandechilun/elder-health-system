package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_verify_request")
public class UserVerifyRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String realName;
    private String idCard;
    private String status;
    private Long reviewerId;
    private String reviewerRemark;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
}
