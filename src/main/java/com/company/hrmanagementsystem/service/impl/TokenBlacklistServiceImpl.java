package com.company.hrmanagementsystem.service.impl;

import com.company.hrmanagementsystem.service.TokenBlacklistService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token黑名单服务实现（基于内存）
 * 生产环境建议使用Redis实现
 */
@Service
public class TokenBlacklistServiceImpl implements TokenBlacklistService {
    
    /**
     * 存储黑名单token，key为token，value为过期时间戳
     */
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();
    
    @Override
    public void addToBlacklist(String token, long expirationTime) {
        blacklist.put(token, expirationTime);
    }
    
    @Override
    public boolean isBlacklisted(String token) {
        if (token == null) {
            return false;
        }
        Long expiration = blacklist.get(token);
        if (expiration == null) {
            return false;
        }
        // 如果过期时间已过，自动清理并返回false
        if (expiration < System.currentTimeMillis()) {
            blacklist.remove(token);
            return false;
        }
        return true;
    }
    
    @Override
    public void cleanupExpiredTokens() {
        long now = System.currentTimeMillis();
        blacklist.entrySet().removeIf(entry -> entry.getValue() < now);
    }
}