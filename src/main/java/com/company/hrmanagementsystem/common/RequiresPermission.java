package com.company.hrmanagementsystem.common;

import java.lang.annotation.*;

/**
 * 权限验证注解
 * 用于方法级别权限控制
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {
    
    /**
     * 需要的权限标识
     */
    Permission value();
    
    /**
     * 是否要求全部权限（默认false，满足任一即可）
     */
    boolean requireAll() default false;
}