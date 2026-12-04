package com.company.hrmanagementsystem.service.impl;

import com.company.hrmanagementsystem.entity.OperationLog;
import com.company.hrmanagementsystem.mapper.OperationLogMapper;
import com.company.hrmanagementsystem.service.OperationLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 操作日志服务实现
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    @Override
    public void log(String operationType, String module, String description,
                    String username, String requestPath, String requestMethod,
                    String requestParams, String result, String errorMessage, String clientIp) {
        OperationLog log = new OperationLog();
        log.setOperationType(operationType);
        log.setModule(module);
        log.setDescription(description);
        log.setUsername(username);
        log.setOperationTime(LocalDateTime.now());
        log.setRequestPath(requestPath);
        log.setRequestMethod(requestMethod);
        log.setRequestParams(requestParams);
        log.setResult(result);
        log.setErrorMessage(errorMessage);
        log.setClientIp(clientIp);
        
        this.save(log);
    }
}