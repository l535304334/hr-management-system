package com.company.hrmanagementsystem.service;

import com.company.hrmanagementsystem.entity.OperationLog;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 操作日志服务接口
 */
public interface OperationLogService extends IService<OperationLog> {
    
    /**
     * 记录操作日志
     */
    void log(String operationType, String module, String description, 
             String username, String requestPath, String requestMethod, 
             String requestParams, String result, String errorMessage, String clientIp);
}