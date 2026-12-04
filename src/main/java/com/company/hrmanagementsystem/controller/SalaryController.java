package com.company.hrmanagementsystem.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.common.Permission;
import com.company.hrmanagementsystem.common.RequiresPermission;
import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.Salary;
import com.company.hrmanagementsystem.service.SalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/salary")
public class SalaryController {

    @Autowired
    private SalaryService salaryService;

    @GetMapping("/list")
    public Result<IPage<Salary>> getSalaryList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long empId,
            @RequestParam(required = false) String salaryMonth) {
        Page<Salary> salaryPage = new Page<>(page, size);
        Map<String, Object> params = Map.of(
                "empId", empId != null ? empId : "",
                "salaryMonth", salaryMonth != null ? salaryMonth : ""
        );
        IPage<Salary> result = salaryService.getSalaryPage(salaryPage, params);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Salary> getSalaryById(@PathVariable Long id) {
        Salary salary = salaryService.getById(id);
        if (salary == null) {
            return Result.error("薪资记录不存在");
        }
        return Result.success(salary);
    }

    @RequiresPermission(Permission.SALARY_ADD)
    @PostMapping
    public Result<Boolean> addSalary(@RequestBody Salary salary) {
        boolean success = salaryService.calculateAndSave(salary);
        if (success) {
            return Result.success(true);
        }
        return Result.error("新增薪资记录失败");
    }

    @RequiresPermission(Permission.SALARY_EDIT)
    @PutMapping
    public Result<Boolean> updateSalary(@RequestBody Salary salary) {
        if (salary.getId() == null) {
            return Result.error("薪资记录ID不能为空");
        }
        boolean success = salaryService.calculateAndUpdate(salary);
        if (success) {
            return Result.success(true);
        }
        return Result.error("更新薪资记录失败");
    }

    @RequiresPermission(Permission.SALARY_DELETE)
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteSalary(@PathVariable Long id) {
        boolean success = salaryService.removeById(id);
        if (success) {
            return Result.success(true);
        }
        return Result.error("删除薪资记录失败");
    }
}
