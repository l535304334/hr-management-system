package com.company.hrmanagementsystem.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 登录响应数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token; // JWT令牌
    private String refreshToken; // 刷新令牌
    private Long userId; // 用户ID
    private String username; // 用户名
    private String name; // 真实姓名
    private List<String> roles; // 用户角色列表
    private Long expiresIn; // token有效期（秒）
}