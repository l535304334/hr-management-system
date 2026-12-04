package com.company.hrmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.common.Permission;
import com.company.hrmanagementsystem.common.RequiresPermission;
import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.BindRequest;
import com.company.hrmanagementsystem.entity.Employee;
import com.company.hrmanagementsystem.entity.User;
import com.company.hrmanagementsystem.mapper.BindRequestMapper;
import com.company.hrmanagementsystem.mapper.UserMapper;
import com.company.hrmanagementsystem.service.BindRequestService;
import com.company.hrmanagementsystem.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 员工基本信息表 前端控制器
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BindRequestService bindRequestService;

    @Autowired
    private BindRequestMapper bindRequestMapper;

    /**
     * 获取当前登录用户绑定的员工信息
     */
    @GetMapping("/current")
    public Result<Employee> getCurrentEmployee() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        Employee employee = employeeService.getByUserId(user.getId());
        if (employee == null) {
            return Result.error("当前用户未绑定员工");
        }
        return Result.success(employee);
    }

    @GetMapping("/list")
    public Result<Page<Employee>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Long deptId) {
        Page<Employee> pageResult = employeeService.getEmployeePage(page, size, name, phone, deptId);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        if (employee == null) {
            return Result.error("员工不存在");
        }
        return Result.success(employee);
    }

    @RequiresPermission(Permission.EMPLOYEE_ADD)
    @PostMapping
    public Result<Employee> add(@RequestBody Employee employee) {
        String empNo = employeeService.getNextEmpNo();
        employee.setEmpNo(empNo);
        employee.setEntryDate(LocalDate.now());
        employee.setStatus((byte) 1);
        employeeService.save(employee);
        return Result.success(employee);
    }

    @RequiresPermission(Permission.EMPLOYEE_EDIT)
    @PutMapping
    public Result<Employee> update(@RequestBody Employee employee) {
        if (employee.getId() == null) {
            return Result.error("员工ID不能为空");
        }
        Employee existingEmployee = employeeService.getById(employee.getId());
        if (existingEmployee == null) {
            return Result.error("员工不存在");
        }
        employeeService.updateById(employee);
        return Result.success(employee);
    }

    @RequiresPermission(Permission.EMPLOYEE_LEAVE)
    @PutMapping("/{id}/leave")
    public Result<Employee> leave(@PathVariable Long id) {
        Employee employee = employeeService.employeeLeave(id);
        if (employee == null) {
            return Result.error("员工不存在");
        }
        return Result.success(employee);
    }

    @RequiresPermission(Permission.EMPLOYEE_DELETE)
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        if (employee == null) {
            return Result.error("员工不存在");
        }
        employeeService.removeById(id);
        return Result.success();
    }

    /**
     * 提交绑定申请（需管理员审批）
     */
    @PutMapping("/{id}/bind-user")
    public Result<String> bindUser(@PathVariable Long id, @RequestBody Map<String, Long> request) {
        Long userId = request.get("userId");
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        Employee employee = employeeService.getById(id);
        if (employee == null) {
            return Result.error("员工不存在");
        }
        if (employee.getUserId() != null) {
            return Result.error("该员工已绑定账号");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        BindRequest bindRequest = new BindRequest();
        bindRequest.setEmployeeId(id);
        bindRequest.setUserId(userId);
        bindRequest.setStatus((byte) 0);
        bindRequest.setCreateTime(LocalDateTime.now());
        bindRequestService.save(bindRequest);
        return Result.success("绑定申请已提交，请等待管理员审批");
    }

    /**
     * 获取绑定申请列表
     */
    @RequiresPermission(Permission.EMPLOYEE_EDIT)
    @GetMapping("/bind-requests")
    public Result<List<BindRequest>> getBindRequests() {
        return Result.success(bindRequestService.listWithDetails());
    }

    /**
     * 审批绑定申请
     */
    @RequiresPermission(Permission.EMPLOYEE_EDIT)
    @PutMapping("/bind-requests/{id}/approve")
    public Result<String> approveBindRequest(@PathVariable Long id, @RequestParam Byte status) {
        BindRequest br = bindRequestService.getById(id);
        if (br == null) {
            return Result.error("申请不存在");
        }
        if (br.getStatus() != 0) {
            return Result.error("该申请已处理");
        }
        if (status != 1 && status != 2) {
            return Result.error("审批状态无效");
        }
        br.setStatus(status);
        br.setApproveTime(LocalDateTime.now());
        bindRequestService.updateById(br);

        if (status == 1) {
            employeeService.bindUser(br.getEmployeeId(), br.getUserId());
        }
        return Result.success(status == 1 ? "审批通过，已绑定" : "已拒绝");
    }

    /**
     * 解绑系统用户
     */
    @RequiresPermission(Permission.EMPLOYEE_EDIT)
    @PutMapping("/{id}/unbind-user")
    public Result<Employee> unbindUser(@PathVariable Long id) {
        Employee employee = employeeService.unbindUser(id);
        if (employee == null) {
            return Result.error("员工不存在");
        }
        return Result.success(employee);
    }

    /**
     * 根据用户ID查询员工信息
     */
    @GetMapping("/by-user/{userId}")
    public Result<Employee> getByUserId(@PathVariable Long userId) {
        Employee employee = employeeService.getByUserId(userId);
        if (employee == null) {
            return Result.error("该用户未绑定员工");
        }
        return Result.success(employee);
    }
}