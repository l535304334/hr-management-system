package com.company.hrmanagementsystem.filter;

import com.company.hrmanagementsystem.common.JwtUtil;
import com.company.hrmanagementsystem.service.OperationLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志拦截器
 */
public class OperationLogInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogInterceptor.class);

    private final OperationLogService operationLogService;
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public OperationLogInterceptor(OperationLogService operationLogService, JwtUtil jwtUtil, ObjectMapper objectMapper) {
        this.operationLogService = operationLogService;
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        try {
            String path = request.getRequestURI();
            
            // 忽略某些路径
            if (shouldIgnore(path)) {
                return;
            }

            String method = request.getMethod();
            String operationType = getOperationType(method);
            String module = getModule(path);
            String description = getDescription(method, module);
            
            String username = getCurrentUsername(request);
            String clientIp = getClientIp(request);
            String requestParams = getRequestParams(request);
            
            String result = ex == null ? "SUCCESS" : "FAILURE";
            String errorMessage = ex != null ? ex.getMessage() : null;

            // 记录日志
            operationLogService.log(operationType, module, description,
                    username, path, method, requestParams, result, errorMessage, clientIp);

        } catch (Exception e) {
            logger.error("记录操作日志失败", e);
        }
    }

    private boolean shouldIgnore(String path) {
        return path.contains("/swagger-ui") || path.contains("/api-docs") ||
               path.contains("/favicon.ico") || path.contains("/webjars");
    }

    private String getOperationType(String method) {
        return switch (method.toUpperCase()) {
            case "POST" -> "CREATE";
            case "PUT" -> "UPDATE";
            case "DELETE" -> "DELETE";
            case "GET" -> "QUERY";
            default -> "OTHER";
        };
    }

    private String getModule(String path) {
        if (path.contains("/employee")) return "员工管理";
        if (path.contains("/department")) return "部门管理";
        if (path.contains("/contract")) return "合同管理";
        if (path.contains("/attendance")) return "考勤管理";
        if (path.contains("/salary")) return "薪资管理";
        if (path.contains("/leave-application")) return "请假申请";
        if (path.contains("/role")) return "角色管理";
        if (path.contains("/user-role")) return "用户角色";
        if (path.contains("/user")) return "用户管理";
        if (path.contains("/stats")) return "数据统计";
        if (path.contains("/reminder")) return "业务提醒";
        return "其他";
    }

    private String getDescription(String method, String module) {
        return switch (method.toUpperCase()) {
            case "POST" -> "新增" + module;
            case "PUT" -> "更新" + module;
            case "DELETE" -> "删除" + module;
            case "GET" -> "查询" + module;
            default -> module + "操作";
        };
    }

    private String getCurrentUsername(HttpServletRequest request) {
        // 优先从Security上下文获取
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            return ((UserDetails) authentication.getPrincipal()).getUsername();
        }
        
        // 从token中获取
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                return jwtUtil.getUsernameFromToken(token);
            } catch (Exception e) {
                logger.warn("从token获取用户名失败", e);
            }
        }
        
        return "anonymous";
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个IP时取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private String getRequestParams(HttpServletRequest request) {
        try {
            Map<String, String[]> parameterMap = request.getParameterMap();
            Map<String, Object> params = new HashMap<>();
            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                String[] values = entry.getValue();
                if (values.length == 1) {
                    params.put(entry.getKey(), values[0]);
                } else {
                    params.put(entry.getKey(), values);
                }
            }
            return objectMapper.writeValueAsString(params);
        } catch (Exception e) {
            return "{}";
        }
    }
}