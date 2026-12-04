package com.company.hrmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.common.Permission;
import com.company.hrmanagementsystem.common.RequiresPermission;
import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.Attendance;
import com.company.hrmanagementsystem.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @RequiresPermission(Permission.ATTENDANCE_CHECKIN)
    @PostMapping("/check-in")
    public Result<Boolean> checkIn(@RequestParam Long empId) {
        try {
            boolean result = attendanceService.checkIn(empId);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @RequiresPermission(Permission.ATTENDANCE_CHECKOUT)
    @PostMapping("/check-out")
    public Result<Boolean> checkOut(@RequestParam Long empId) {
        try {
            boolean result = attendanceService.checkOut(empId);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<Page<Attendance>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long empId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<Attendance> result = attendanceService.listPage(page, size, empId, startDate, endDate);
        return Result.success(result);
    }

    @GetMapping("/abnormal")
    public Result<Page<Attendance>> abnormal(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Attendance> result = attendanceService.listAbnormal(page, size);
        return Result.success(result);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(
            @RequestParam Long empId,
            @RequestParam Integer year,
            @RequestParam Integer month) {
        Map<String, Object> result = attendanceService.getStats(empId, year, month);
        return Result.success(result);
    }
}
