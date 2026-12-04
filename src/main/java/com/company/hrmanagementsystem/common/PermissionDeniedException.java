package com.company.hrmanagementsystem.common;

/**
 * 权限不足异常
 */
public class PermissionDeniedException extends RuntimeException {
    
    public PermissionDeniedException(String message) {
        super(message);
    }
    
    public PermissionDeniedException(String permission, String description) {
        super("权限不足：需要权限 [" + permission + "] - " + description);
    }
}