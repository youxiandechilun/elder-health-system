package com.elder.health.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

// ──── 登录/注册 ────
@Data
public class LoginDTO {
    @NotBlank(message = "账号不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    private String role; // 用于服务端区分 community/volunteer
}
