package com.company.hrmanagementsystem.common;

/**
 * Token无效异常
 */
public class InvalidTokenException extends RuntimeException {
    
    public InvalidTokenException(String message) {
        super(message);
    }
}