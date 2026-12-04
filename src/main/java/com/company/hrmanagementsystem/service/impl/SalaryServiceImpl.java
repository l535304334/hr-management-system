package com.company.hrmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.hrmanagementsystem.entity.Salary;
import com.company.hrmanagementsystem.mapper.SalaryMapper;
import com.company.hrmanagementsystem.service.SalaryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class SalaryServiceImpl extends ServiceImpl<SalaryMapper, Salary> implements SalaryService {

    @Override
    public IPage<Salary> getSalaryPage(Page<Salary> page, Map<String, Object> params) {
        LambdaQueryWrapper<Salary> wrapper = new LambdaQueryWrapper<>();

        if (params != null) {
            Object empId = params.get("empId");
            if (empId != null && StringUtils.hasText(empId.toString())) {
                wrapper.eq(Salary::getEmpId, Long.parseLong(empId.toString()));
            }

            Object salaryMonth = params.get("salaryMonth");
            if (salaryMonth != null && StringUtils.hasText(salaryMonth.toString())) {
                wrapper.eq(Salary::getSalaryMonth, salaryMonth.toString());
            }
        }

        wrapper.orderByDesc(Salary::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public boolean calculateAndSave(Salary salary) {
        calculateNetSalary(salary);
        return this.save(salary);
    }

    @Override
    public boolean calculateAndUpdate(Salary salary) {
        calculateNetSalary(salary);
        return this.updateById(salary);
    }

    private void calculateNetSalary(Salary salary) {
        BigDecimal basicSalary = salary.getBasicSalary() != null ? salary.getBasicSalary() : BigDecimal.ZERO;
        BigDecimal bonus = salary.getBonus() != null ? salary.getBonus() : BigDecimal.ZERO;
        BigDecimal deduction = salary.getDeduction() != null ? salary.getDeduction() : BigDecimal.ZERO;

        BigDecimal netSalary = basicSalary.add(bonus).subtract(deduction);
        salary.setNetSalary(netSalary);
    }

    @Override
    public Map<String, Object> getSalaryStats(Long deptId, Integer year, Integer month) {
        LambdaQueryWrapper<Salary> wrapper = new LambdaQueryWrapper<>();

        if (month != null) {
            String salaryMonth = year + "-" + String.format("%02d", month);
            wrapper.eq(Salary::getSalaryMonth, salaryMonth);
        } else {
            // 查询全年数据
            String startMonth = year + "-01";
            String endMonth = year + "-12";
            wrapper.between(Salary::getSalaryMonth, startMonth, endMonth);
        }

        List<Salary> salaryList = this.list(wrapper);

        BigDecimal totalBasicSalary = BigDecimal.ZERO;
        BigDecimal totalBonus = BigDecimal.ZERO;
        BigDecimal totalDeduction = BigDecimal.ZERO;
        BigDecimal totalNetSalary = BigDecimal.ZERO;
        long recordCount = salaryList.size();

        for (Salary salary : salaryList) {
            if (salary.getBasicSalary() != null) {
                totalBasicSalary = totalBasicSalary.add(salary.getBasicSalary());
            }
            if (salary.getBonus() != null) {
                totalBonus = totalBonus.add(salary.getBonus());
            }
            if (salary.getDeduction() != null) {
                totalDeduction = totalDeduction.add(salary.getDeduction());
            }
            if (salary.getNetSalary() != null) {
                totalNetSalary = totalNetSalary.add(salary.getNetSalary());
            }
        }

        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("year", year);
        stats.put("month", month);
        stats.put("deptId", deptId);
        stats.put("recordCount", recordCount);
        stats.put("totalBasicSalary", totalBasicSalary);
        stats.put("totalBonus", totalBonus);
        stats.put("totalDeduction", totalDeduction);
        stats.put("totalNetSalary", totalNetSalary);
        return stats;
    }

    @Override
    public double sumCurrentMonthSalary() {
        java.time.LocalDate now = java.time.LocalDate.now();
        String salaryMonth = now.getYear() + "-" + String.format("%02d", now.getMonthValue());
        
        LambdaQueryWrapper<Salary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Salary::getSalaryMonth, salaryMonth);
        
        List<Salary> salaryList = this.list(wrapper);
        
        BigDecimal total = BigDecimal.ZERO;
        for (Salary salary : salaryList) {
            if (salary.getNetSalary() != null) {
                total = total.add(salary.getNetSalary());
            }
        }
        
        return total.doubleValue();
    }
}