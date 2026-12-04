package com.company.hrmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.company.hrmanagementsystem.entity.Employee;

/**
 * <p>
 * 员工基本信息表 服务类
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
public interface EmployeeService extends IService<Employee> {

    Page<Employee> getEmployeePage(Integer page, Integer size, String name, String phone, Long deptId);

    String getNextEmpNo();

    Employee employeeLeave(Long id);

    /**
     * 绑定系统用户
     */
    Employee bindUser(Long empId, Long userId);

    /**
     * 解绑系统用户
     */
    Employee unbindUser(Long empId);

    /**
     * 根据用户ID查询员工
     */
    Employee getByUserId(Long userId);

    /**
     * 获取员工统计信息（部门分布、岗位分布）
     */
    java.util.Map<String, Object> getEmployeeStats();
}