package com.company.hrmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.company.hrmanagementsystem.entity.Attendance;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceService extends IService<Attendance> {

    boolean checkIn(Long empId);

    boolean checkOut(Long empId);

    Page<Attendance> listPage(Integer page, Integer size, Long empId, LocalDate startDate, LocalDate endDate);

    Page<Attendance> listAbnormal(Integer page, Integer size);

    Map<String, Object> getStats(Long empId, Integer year, Integer month);

    /**
     * 获取部门考勤统计
     */
    Map<String, Object> getDepartmentStats(Integer year, Integer month);

    /**
     * 获取考勤异常提醒（连续3天缺勤）
     */
    List<Map<String, Object>> getAbnormalAttendance();

    /**
     * 统计今日考勤人数
     */
    long countTodayAttendance();
}