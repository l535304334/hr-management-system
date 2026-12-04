package com.company.hrmanagementsystem.service;

/**
 * Token黑名单服务接口
 */
public interface TokenBlacklistService {
    
    /**
     * 将token加入黑名单
     */
    void addToBlacklist(String token, long expirationTime);
    
    /**
     * 检查token是否在黑名单中
     */
    boolean isBlacklisted(String token);
    
    /**
     * 清理过期的黑名单记录
     */
    void cleanupExpiredTokens();
}