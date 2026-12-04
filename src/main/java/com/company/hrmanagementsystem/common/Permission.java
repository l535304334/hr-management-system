package com.company.hrmanagementsystem.common;

/**
 * 系统权限标识枚举
 * 定义菜单和按钮级别的权限
 */
public enum Permission {
    
    // ========== 系统管理 ==========
    SYSTEM_USER_VIEW("system:user:view", "用户查看"),
    SYSTEM_USER_ADD("system:user:add", "用户新增"),
    SYSTEM_USER_EDIT("system:user:edit", "用户修改"),
    SYSTEM_USER_DELETE("system:user:delete", "用户删除"),
    
    SYSTEM_ROLE_VIEW("system:role:view", "角色查看"),
    SYSTEM_ROLE_ADD("system:role:add", "角色新增"),
    SYSTEM_ROLE_EDIT("system:role:edit", "角色修改"),
    SYSTEM_ROLE_DELETE("system:role:delete", "角色删除"),
    
    // ========== 员工管理 ==========
    EMPLOYEE_VIEW("employee:view", "员工查看"),
    EMPLOYEE_ADD("employee:add", "员工新增"),
    EMPLOYEE_EDIT("employee:edit", "员工修改"),
    EMPLOYEE_DELETE("employee:delete", "员工删除"),
    EMPLOYEE_LEAVE("employee:leave", "员工离职"),
    
    // ========== 部门管理 ==========
    DEPARTMENT_VIEW("department:view", "部门查看"),
    DEPARTMENT_ADD("department:add", "部门新增"),
    DEPARTMENT_EDIT("department:edit", "部门修改"),
    DEPARTMENT_DELETE("department:delete", "部门删除"),
    
    // ========== 合同管理 ==========
    CONTRACT_VIEW("contract:view", "合同查看"),
    CONTRACT_ADD("contract:add", "合同新增"),
    CONTRACT_EDIT("contract:edit", "合同修改"),
    CONTRACT_DELETE("contract:delete", "合同删除"),
    CONTRACT_EXPIRING("contract:expiring", "合同到期提醒"),
    
    // ========== 考勤管理 ==========
    ATTENDANCE_VIEW("attendance:view", "考勤查看"),
    ATTENDANCE_CHECKIN("attendance:checkin", "考勤签到"),
    ATTENDANCE_CHECKOUT("attendance:checkout", "考勤签退"),
    ATTENDANCE_STATS("attendance:stats", "考勤统计"),
    
    // ========== 薪资管理 ==========
    SALARY_VIEW("salary:view", "薪资查看"),
    SALARY_ADD("salary:add", "薪资新增"),
    SALARY_EDIT("salary:edit", "薪资修改"),
    SALARY_DELETE("salary:delete", "薪资删除"),
    
    // ========== 请假管理 ==========
    LEAVE_VIEW("leave:view", "请假查看"),
    LEAVE_SUBMIT("leave:submit", "请假提交"),
    LEAVE_APPROVE("leave:approve", "请假审批");
    
    private final String code;
    private final String description;
    
    Permission(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
}