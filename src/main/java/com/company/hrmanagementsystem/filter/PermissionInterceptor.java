package com.company.hrmanagementsystem.filter;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.hrmanagementsystem.common.Permission;
import com.company.hrmanagementsystem.common.PermissionDeniedException;
import com.company.hrmanagementsystem.common.RequiresPermission;
import com.company.hrmanagementsystem.entity.Role;
import com.company.hrmanagementsystem.entity.User;
import com.company.hrmanagementsystem.mapper.UserMapper;
import com.company.hrmanagementsystem.service.UserRoleService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 权限拦截器
 * 用于方法级别权限验证
 */
public class PermissionInterceptor implements HandlerInterceptor {
    
    private final UserRoleService userRoleService;
    private final UserMapper userMapper;
    
    private static final Map<String, Set<String>> ROLE_PERMISSION_MAP = Map.of(
        "ADMIN", Set.of(
            Permission.SYSTEM_USER_VIEW.getCode(),
            Permission.SYSTEM_USER_ADD.getCode(),
            Permission.SYSTEM_USER_EDIT.getCode(),
            Permission.SYSTEM_USER_DELETE.getCode(),
            Permission.SYSTEM_ROLE_VIEW.getCode(),
            Permission.SYSTEM_ROLE_ADD.getCode(),
            Permission.SYSTEM_ROLE_EDIT.getCode(),
            Permission.SYSTEM_ROLE_DELETE.getCode(),
            Permission.EMPLOYEE_VIEW.getCode(),
            Permission.EMPLOYEE_ADD.getCode(),
            Permission.EMPLOYEE_EDIT.getCode(),
            Permission.EMPLOYEE_DELETE.getCode(),
            Permission.EMPLOYEE_LEAVE.getCode(),
            Permission.DEPARTMENT_VIEW.getCode(),
            Permission.DEPARTMENT_ADD.getCode(),
            Permission.DEPARTMENT_EDIT.getCode(),
            Permission.DEPARTMENT_DELETE.getCode(),
            Permission.CONTRACT_VIEW.getCode(),
            Permission.CONTRACT_ADD.getCode(),
            Permission.CONTRACT_EDIT.getCode(),
            Permission.CONTRACT_DELETE.getCode(),
            Permission.CONTRACT_EXPIRING.getCode(),
            Permission.ATTENDANCE_VIEW.getCode(),
            Permission.ATTENDANCE_CHECKIN.getCode(),
            Permission.ATTENDANCE_CHECKOUT.getCode(),
            Permission.ATTENDANCE_STATS.getCode(),
            Permission.SALARY_VIEW.getCode(),
            Permission.SALARY_ADD.getCode(),
            Permission.SALARY_EDIT.getCode(),
            Permission.SALARY_DELETE.getCode(),
            Permission.LEAVE_VIEW.getCode(),
            Permission.LEAVE_SUBMIT.getCode(),
            Permission.LEAVE_APPROVE.getCode()
        ),
        "HR", Set.of(
            Permission.EMPLOYEE_VIEW.getCode(),
            Permission.EMPLOYEE_ADD.getCode(),
            Permission.EMPLOYEE_EDIT.getCode(),
            Permission.EMPLOYEE_DELETE.getCode(),
            Permission.EMPLOYEE_LEAVE.getCode(),
            Permission.DEPARTMENT_VIEW.getCode(),
            Permission.DEPARTMENT_ADD.getCode(),
            Permission.DEPARTMENT_EDIT.getCode(),
            Permission.DEPARTMENT_DELETE.getCode(),
            Permission.CONTRACT_VIEW.getCode(),
            Permission.CONTRACT_ADD.getCode(),
            Permission.CONTRACT_EDIT.getCode(),
            Permission.CONTRACT_EXPIRING.getCode(),
            Permission.ATTENDANCE_VIEW.getCode(),
            Permission.ATTENDANCE_CHECKIN.getCode(),
            Permission.ATTENDANCE_CHECKOUT.getCode(),
            Permission.ATTENDANCE_STATS.getCode(),
            Permission.SALARY_VIEW.getCode(),
            Permission.SALARY_ADD.getCode(),
            Permission.SALARY_EDIT.getCode(),
            Permission.SALARY_DELETE.getCode(),
            Permission.LEAVE_VIEW.getCode(),
            Permission.LEAVE_SUBMIT.getCode(),
            Permission.LEAVE_APPROVE.getCode()
        ),
        "EMPLOYEE", Set.of(
            Permission.ATTENDANCE_VIEW.getCode(),
            Permission.ATTENDANCE_CHECKIN.getCode(),
            Permission.ATTENDANCE_CHECKOUT.getCode(),
            Permission.LEAVE_VIEW.getCode(),
            Permission.LEAVE_SUBMIT.getCode()
        )
    );
    
    public PermissionInterceptor(UserRoleService userRoleService, UserMapper userMapper) {
        this.userRoleService = userRoleService;
        this.userMapper = userMapper;
    }
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        
        RequiresPermission permissionAnnotation = method.getAnnotation(RequiresPermission.class);
        if (permissionAnnotation == null) {
            return true;
        }
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new PermissionDeniedException("用户未登录");
        }
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();
        
        Set<String> userPermissions = getUserPermissions(username);
        
        Permission requiredPermission = permissionAnnotation.value();
        String requiredPermissionCode = requiredPermission.getCode();
        
        if (!userPermissions.contains(requiredPermissionCode)) {
            throw new PermissionDeniedException(requiredPermissionCode, requiredPermission.getDescription());
        }
        
        return true;
    }
    
    private Set<String> getUserPermissions(String username) {
        Set<String> permissions = new HashSet<>();
        
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return permissions;
        }
        
        List<Role> roles = userRoleService.getRolesByUserId(user.getId());
        for (Role role : roles) {
            Set<String> rolePermissions = ROLE_PERMISSION_MAP.get(role.getRoleCode());
            if (rolePermissions != null) {
                permissions.addAll(rolePermissions);
            }
        }
        
        return permissions;
    }
}