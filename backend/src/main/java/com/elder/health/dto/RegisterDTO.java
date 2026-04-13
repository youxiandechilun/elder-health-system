package com.elder.health.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank private String name;
    @NotBlank private String phone;
    @NotBlank @Size(min = 6) private String password;
    @NotBlank private String role;
    private String elderUid; // 亲属端绑定长者
    private String idCard;   // 服务端认证
    
    // 长者信息扩展字段
    private String gender;
    private String dob;
    private Long communityId;
    private String communityName;
    private String building;
    private String unit;
    private String room;
    private String emergencyContact;
    private String emergencyPhone;
    private String healthRisk;
}
