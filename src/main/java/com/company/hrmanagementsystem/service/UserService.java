package com.company.hrmanagementsystem.service;

import com.company.hrmanagementsystem.common.LoginRequest;
import com.company.hrmanagementsystem.common.LoginResponse;
import com.company.hrmanagementsystem.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<User> {
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);
    
    /**
     * 刷新token
     */
    LoginResponse refreshToken(String refreshToken);
    
    /**
     * 用户登出
     */
    void logout(String token);
    
    /**
     * 根据用户名获取用户角色列表
     */
    java.util.List<String> getUserRoles(String username);
}