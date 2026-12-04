package com.company.hrmanagementsystem.config;

import com.company.hrmanagementsystem.common.JwtUtil;
import com.company.hrmanagementsystem.filter.OperationLogInterceptor;
import com.company.hrmanagementsystem.filter.PermissionInterceptor;
import com.company.hrmanagementsystem.mapper.UserMapper;
import com.company.hrmanagementsystem.service.OperationLogService;
import com.company.hrmanagementsystem.service.UserRoleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    private final UserRoleService userRoleService;
    private final OperationLogService operationLogService;
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final UserMapper userMapper;
    
    public WebMvcConfig(UserRoleService userRoleService,
                       OperationLogService operationLogService,
                       JwtUtil jwtUtil,
                       ObjectMapper objectMapper,
                       UserMapper userMapper) {
        this.userRoleService = userRoleService;
        this.operationLogService = operationLogService;
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
        this.userMapper = userMapper;
    }
    
    /**
     * 注册拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 权限拦截器
        registry.addInterceptor(permissionInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/user/login", "/user/refresh", "/favicon.ico",
                        "/swagger-ui/**", "/swagger-ui.html", "/api-docs/**", "/v3/api-docs/**", "/webjars/**");
        
        // 操作日志拦截器
        registry.addInterceptor(operationLogInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/user/login", "/user/refresh", "/favicon.ico",
                        "/swagger-ui/**", "/swagger-ui.html", "/api-docs/**", "/v3/api-docs/**", "/webjars/**");
    }
    
    @Bean
    public PermissionInterceptor permissionInterceptor() {
        return new PermissionInterceptor(userRoleService, userMapper);
    }
    
    @Bean
    public OperationLogInterceptor operationLogInterceptor() {
        return new OperationLogInterceptor(operationLogService, jwtUtil, objectMapper);
    }
}