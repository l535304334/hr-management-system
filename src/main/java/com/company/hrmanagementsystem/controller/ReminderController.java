package com.company.hrmanagementsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.Contract;
import com.company.hrmanagementsystem.entity.Employee;
import com.company.hrmanagementsystem.service.AttendanceService;
import com.company.hrmanagementsystem.service.ContractService;
import com.company.hrmanagementsystem.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.MonthDay;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 业务提醒控制器
 */
@RestController
@RequestMapping("/reminder")
public class ReminderController {

    @Autowired
    private ContractService contractService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private AttendanceService attendanceService;

    /**
     * 合同到期提醒（30天内）
     */
    @GetMapping("/contract-expiring")
    public Result<List<Contract>> contractExpiring() {
        List<Contract> contracts = contractService.getExpiringContracts();
        return Result.success(contracts);
    }

    /**
     * 员工生日提醒（7天内）
     */
    @GetMapping("/employee-birthday")
    public Result<List<Map<String, Object>>> birthdayReminder() {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getStatus, (byte) 1).isNotNull(Employee::getBirthday);
        List<Employee> activeEmployees = employeeService.list(wrapper);

        LocalDate today = LocalDate.now();
        MonthDay todayMD = MonthDay.from(today);
        MonthDay futureMD = MonthDay.from(today.plusDays(7));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Employee emp : activeEmployees) {
            if (emp.getBirthday() == null) {
                continue;
            }
            MonthDay birthdayMD = MonthDay.from(emp.getBirthday());
            boolean inRange;
            if (todayMD.isBefore(futureMD) || todayMD.equals(futureMD)) {
                inRange = !birthdayMD.isBefore(todayMD) && !birthdayMD.isAfter(futureMD);
            } else {
                inRange = !birthdayMD.isBefore(todayMD) || !birthdayMD.isAfter(futureMD);
            }
            if (inRange) {
                Map<String, Object> info = new java.util.HashMap<>();
                info.put("empId", emp.getId());
                info.put("empName", emp.getName());
                info.put("empNo", emp.getEmpNo());
                info.put("birthday", emp.getBirthday().toString());
                info.put("daysUntil", computeDaysUntilBirthday(today, birthdayMD));
                result.add(info);
            }
        }
        return Result.success(result);
    }

    private long computeDaysUntilBirthday(LocalDate today, MonthDay birthdayMD) {
        LocalDate nextBirthday = birthdayMD.atYear(today.getYear());
        if (!nextBirthday.isAfter(today)) {
            nextBirthday = birthdayMD.atYear(today.getYear() + 1);
        }
        return today.until(nextBirthday).getDays();
    }

    /**
     * 考勤异常提醒（连续3天缺勤）
     */
    @GetMapping("/attendance-abnormal")
    public Result<List<Map<String, Object>>> attendanceAbnormal() {
        List<Map<String, Object>> abnormalList = attendanceService.getAbnormalAttendance();
        return Result.success(abnormalList);
    }
}