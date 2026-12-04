package com.company.hrmanagementsystem.controller;

import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.service.AttendanceService;
import com.company.hrmanagementsystem.service.EmployeeService;
import com.company.hrmanagementsystem.service.LeaveApplicationService;
import com.company.hrmanagementsystem.service.SalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 数据统计控制器
 */
@RestController
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private SalaryService salaryService;

    @Autowired
    private LeaveApplicationService leaveApplicationService;

    /**
     * 员工结构统计（部门分布、岗位分布）
     */
    @GetMapping("/employee-structure")
    public Result<Map<String, Object>> employeeStructure() {
        Map<String, Object> stats = employeeService.getEmployeeStats();
        return Result.success(stats);
    }

    /**
     * 考勤月度统计
     */
    @GetMapping("/attendance-monthly")
    public Result<Map<String, Object>> attendanceMonthly(
            @RequestParam(required = false) Long empId,
            @RequestParam Integer year,
            @RequestParam Integer month) {
        Map<String, Object> stats;
        if (empId != null) {
            stats = attendanceService.getStats(empId, year, month);
        } else {
            stats = attendanceService.getDepartmentStats(year, month);
        }
        return Result.success(stats);
    }

    /**
     * 薪资成本统计（部门/月度）
     */
    @GetMapping("/salary-cost")
    public Result<Map<String, Object>> salaryCost(
            @RequestParam(required = false) Long deptId,
            @RequestParam Integer year,
            @RequestParam(required = false) Integer month) {
        Map<String, Object> stats = salaryService.getSalaryStats(deptId, year, month);
        return Result.success(stats);
    }

    /**
     * 概览统计（今日考勤、本月薪资、待审批请假等）
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> overview = new java.util.HashMap<>();
        overview.put("todayAttendance", attendanceService.countTodayAttendance());
        overview.put("monthlySalary", salaryService.sumCurrentMonthSalary());
        overview.put("pendingLeave", leaveApplicationService.countPendingApplications());
        return Result.success(overview);
    }
}