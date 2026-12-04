package com.company.hrmanagementsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.hrmanagementsystem.common.Permission;
import com.company.hrmanagementsystem.common.RequiresPermission;
import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.Department;
import com.company.hrmanagementsystem.entity.Employee;
import com.company.hrmanagementsystem.service.DepartmentService;
import com.company.hrmanagementsystem.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/list")
    public Result<List<Department>> list() {
        List<Department> list = departmentService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Department> getById(@PathVariable Long id) {
        Department department = departmentService.getById(id);
        if (department == null) {
            return Result.error("部门不存在");
        }
        return Result.success(department);
    }

    @RequiresPermission(Permission.DEPARTMENT_ADD)
    @PostMapping
    public Result<Department> add(@RequestBody Department department) {
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getDeptName, department.getDeptName());
        if (departmentService.count(wrapper) > 0) {
            return Result.error("部门名称已存在");
        }
        departmentService.save(department);
        return Result.success(department);
    }

    @RequiresPermission(Permission.DEPARTMENT_EDIT)
    @PutMapping
    public Result<Department> update(@RequestBody Department department) {
        if (department.getId() == null) {
            return Result.error("部门ID不能为空");
        }
        Department existing = departmentService.getById(department.getId());
        if (existing == null) {
            return Result.error("部门不存在");
        }
        departmentService.updateById(department);
        return Result.success(department);
    }

    @RequiresPermission(Permission.DEPARTMENT_DELETE)
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Department department = departmentService.getById(id);
        if (department == null) {
            return Result.error("部门不存在");
        }
        LambdaQueryWrapper<Employee> empWrapper = new LambdaQueryWrapper<>();
        empWrapper.eq(Employee::getDeptId, id);
        if (employeeService.count(empWrapper) > 0) {
            return Result.error("该部门下存在员工，无法删除");
        }
        departmentService.removeById(id);
        return Result.success();
    }
}
