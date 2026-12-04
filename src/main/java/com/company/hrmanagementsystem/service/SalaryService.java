package com.company.hrmanagementsystem.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.company.hrmanagementsystem.entity.Salary;

import java.util.Map;

public interface SalaryService extends IService<Salary> {

    IPage<Salary> getSalaryPage(Page<Salary> page, Map<String, Object> params);

    boolean calculateAndSave(Salary salary);

    boolean calculateAndUpdate(Salary salary);

    /**
     * 获取薪资统计（部门/月度薪资成本）
     */
    Map<String, Object> getSalaryStats(Long deptId, Integer year, Integer month);

    /**
     * 统计本月薪资总额
     */
    double sumCurrentMonthSalary();
}