package com.company.hrmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.entity.Department;
import com.company.hrmanagementsystem.entity.Employee;
import com.company.hrmanagementsystem.entity.User;
import com.company.hrmanagementsystem.mapper.DepartmentMapper;
import com.company.hrmanagementsystem.mapper.EmployeeMapper;
import com.company.hrmanagementsystem.mapper.UserMapper;
import com.company.hrmanagementsystem.service.EmployeeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 员工基本信息表 服务实现类
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    private final UserMapper userMapper;
    private final DepartmentMapper departmentMapper;

    public EmployeeServiceImpl(UserMapper userMapper, DepartmentMapper departmentMapper) {
        this.userMapper = userMapper;
        this.departmentMapper = departmentMapper;
    }

    @Override
    public Page<Employee> getEmployeePage(Integer page, Integer size, String name, String phone, Long deptId) {
        Page<Employee> pageParam = new Page<>(page, size, false);
        return baseMapper.selectEmployeePage(pageParam, name, phone, deptId);
    }

    @Override
    public String getNextEmpNo() {
        String datePrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String empNoPrefix = "EMP" + datePrefix;

        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Employee::getEmpNo, empNoPrefix);
        queryWrapper.orderByDesc(Employee::getEmpNo);
        queryWrapper.last("LIMIT 1");

        Employee lastEmployee = this.getOne(queryWrapper);

        int sequence = 1;
        if (lastEmployee != null) {
            String lastEmpNo = lastEmployee.getEmpNo();
            if (lastEmpNo != null && lastEmpNo.length() >= empNoPrefix.length() + 4) {
                String lastSequence = lastEmpNo.substring(empNoPrefix.length());
                try {
                    sequence = Integer.parseInt(lastSequence) + 1;
                } catch (NumberFormatException e) {
                    sequence = 1;
                }
            }
        }

        return empNoPrefix + String.format("%04d", sequence);
    }

    @Override
    public Employee employeeLeave(Long id) {
        Employee employee = this.getById(id);
        if (employee == null) {
            return null;
        }
        employee.setStatus((byte) 0);
        employee.setLeaveDate(LocalDate.now());
        this.updateById(employee);
        return employee;
    }

    @Override
    public Employee bindUser(Long empId, Long userId) {
        Employee employee = this.getById(empId);
        if (employee == null) {
            return null;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }

        employee.setUserId(userId);
        this.updateById(employee);
        return employee;
    }

    @Override
    public Employee unbindUser(Long empId) {
        Employee employee = this.getById(empId);
        if (employee == null) {
            return null;
        }

        LambdaUpdateWrapper<Employee> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Employee::getId, empId);
        wrapper.set(Employee::getUserId, null);
        this.update(wrapper);
        employee.setUserId(null);
        return employee;
    }

    @Override
    public Employee getByUserId(Long userId) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getUserId, userId);
        return this.getOne(wrapper);
    }

    @Override
    public Map<String, Object> getEmployeeStats() {
        List<Employee> employees = this.list();
        
        Map<Long, String> deptNameMap = departmentMapper.selectList(null).stream()
            .collect(Collectors.toMap(Department::getId, Department::getDeptName));

        Map<String, Long> deptDistribution = new java.util.LinkedHashMap<>();
        Map<String, Long> positionDistribution = new java.util.LinkedHashMap<>();
        long totalCount = employees.size();
        long activeCount = 0;
        long leaveCount = 0;

        for (Employee emp : employees) {
            if (emp.getDeptId() != null) {
                String deptName = deptNameMap.getOrDefault(emp.getDeptId(), "部门" + emp.getDeptId());
                deptDistribution.merge(deptName, 1L, Long::sum);
            }
            
            if (emp.getPosition() != null && !emp.getPosition().isEmpty()) {
                positionDistribution.merge(emp.getPosition(), 1L, Long::sum);
            }
            
            if (emp.getStatus() != null) {
                if (emp.getStatus() == 1) {
                    activeCount++;
                } else {
                    leaveCount++;
                }
            }
        }

        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalCount", totalCount);
        stats.put("activeCount", activeCount);
        stats.put("leaveCount", leaveCount);
        stats.put("deptDistribution", deptDistribution);
        stats.put("positionDistribution", positionDistribution);
        return stats;
    }
}