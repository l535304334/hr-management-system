package com.company.hrmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.entity.Attendance;
import com.company.hrmanagementsystem.entity.Employee;
import com.company.hrmanagementsystem.mapper.AttendanceMapper;
import com.company.hrmanagementsystem.mapper.EmployeeMapper;
import com.company.hrmanagementsystem.service.AttendanceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AttendanceServiceImpl extends ServiceImpl<AttendanceMapper, Attendance> implements AttendanceService {

    @Autowired
    private EmployeeMapper employeeMapper;

    private static final LocalTime CHECK_IN_NORMAL_TIME = LocalTime.of(9, 0);
    private static final LocalTime CHECK_OUT_EARLY_TIME = LocalTime.of(18, 0);
    private static final Byte STATUS_NORMAL = 1;
    private static final Byte STATUS_LATE = 2;
    private static final Byte STATUS_EARLY_LEAVE = 3;
    private static final Byte STATUS_ABSENT = 4;
    private static final int ABNORMAL_CONSECUTIVE_DAYS = 3;
    private static final int CHECK_RANGE_DAYS = 7;

    @Override
    public boolean checkIn(Long empId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getEmpId, empId)
               .eq(Attendance::getAttendDate, today);
        Attendance existAttendance = this.getOne(wrapper);
        if (existAttendance != null) {
            throw new RuntimeException("今日已有签到记录");
        }

        Attendance attendance = new Attendance();
        attendance.setEmpId(empId);
        attendance.setAttendDate(today);
        attendance.setCheckInTime(now);
        attendance.setCreateTime(now);

        if (now.toLocalTime().isAfter(CHECK_IN_NORMAL_TIME)) {
            attendance.setStatus(STATUS_LATE);
        } else {
            attendance.setStatus(STATUS_NORMAL);
        }

        return this.save(attendance);
    }

    @Override
    public boolean checkOut(Long empId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getEmpId, empId)
               .eq(Attendance::getAttendDate, today);
        Attendance attendance = this.getOne(wrapper);
        if (attendance == null) {
            throw new RuntimeException("今日尚未签到，请先签到");
        }
        if (attendance.getCheckOutTime() != null) {
            throw new RuntimeException("今日已签退");
        }

        attendance.setCheckOutTime(now);

        if (now.toLocalTime().isBefore(CHECK_OUT_EARLY_TIME)) {
            attendance.setStatus(STATUS_EARLY_LEAVE);
        }

        return this.updateById(attendance);
    }

    @Override
    public Page<Attendance> listPage(Integer page, Integer size, Long empId, LocalDate startDate, LocalDate endDate) {
        Page<Attendance> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();

        if (empId != null) {
            wrapper.eq(Attendance::getEmpId, empId);
        }
        if (startDate != null) {
            wrapper.ge(Attendance::getAttendDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Attendance::getAttendDate, endDate);
        }

        wrapper.orderByDesc(Attendance::getAttendDate);
        return this.page(pageParam, wrapper);
    }

    @Override
    public Page<Attendance> listAbnormal(Integer page, Integer size) {
        Page<Attendance> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Attendance::getStatus, STATUS_LATE, STATUS_EARLY_LEAVE, STATUS_ABSENT)
              .orderByDesc(Attendance::getAttendDate);
        return this.page(pageParam, wrapper);
    }

    @Override
    public Map<String, Object> getStats(Long empId, Integer year, Integer month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getEmpId, empId)
               .ge(Attendance::getAttendDate, startDate)
               .le(Attendance::getAttendDate, endDate);

        List<Attendance> attendanceList = this.list(wrapper);

        int workDays = 0;
        int lateCount = 0;
        int earlyLeaveCount = 0;
        int normalCount = 0;

        for (Attendance attendance : attendanceList) {
            workDays++;
            if (STATUS_LATE.equals(attendance.getStatus())) {
                lateCount++;
            } else if (STATUS_EARLY_LEAVE.equals(attendance.getStatus())) {
                earlyLeaveCount++;
            } else if (STATUS_NORMAL.equals(attendance.getStatus())) {
                normalCount++;
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("empId", empId);
        stats.put("year", year);
        stats.put("month", month);
        stats.put("workDays", workDays);
        stats.put("lateCount", lateCount);
        stats.put("earlyLeaveCount", earlyLeaveCount);
        stats.put("normalCount", normalCount);
        return stats;
    }

    @Override
    public Map<String, Object> getDepartmentStats(Integer year, Integer month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Attendance::getAttendDate, startDate)
               .le(Attendance::getAttendDate, endDate);

        List<Attendance> attendanceList = this.list(wrapper);

        int totalAttendance = attendanceList.size();
        int lateCount = 0;
        int earlyLeaveCount = 0;
        int normalCount = 0;

        for (Attendance attendance : attendanceList) {
            if (STATUS_LATE.equals(attendance.getStatus())) {
                lateCount++;
            } else if (STATUS_EARLY_LEAVE.equals(attendance.getStatus())) {
                earlyLeaveCount++;
            } else if (STATUS_NORMAL.equals(attendance.getStatus())) {
                normalCount++;
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("year", year);
        stats.put("month", month);
        stats.put("totalAttendance", totalAttendance);
        stats.put("lateCount", lateCount);
        stats.put("earlyLeaveCount", earlyLeaveCount);
        stats.put("normalCount", normalCount);
        return stats;
    }

    @Override
    public List<Map<String, Object>> getAbnormalAttendance() {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        LambdaQueryWrapper<Employee> empWrapper = new LambdaQueryWrapper<>();
        empWrapper.eq(Employee::getStatus, (byte) 1);
        List<Employee> activeEmployees = employeeMapper.selectList(empWrapper);

        if (activeEmployees.isEmpty()) {
            return result;
        }

        LocalDate rangeStart = today.minusDays(CHECK_RANGE_DAYS);

        LambdaQueryWrapper<Attendance> attWrapper = new LambdaQueryWrapper<>();
        attWrapper.ge(Attendance::getAttendDate, rangeStart)
                  .le(Attendance::getAttendDate, today);
        List<Attendance> recentAttendance = this.list(attWrapper);

        Map<Long, Set<LocalDate>> empAttendDates = recentAttendance.stream()
            .collect(Collectors.groupingBy(
                Attendance::getEmpId,
                Collectors.mapping(Attendance::getAttendDate, Collectors.toSet())
            ));

        for (Employee emp : activeEmployees) {
            Set<LocalDate> attendedDates = empAttendDates.getOrDefault(emp.getId(), Set.of());
            int consecutiveMiss = 0;
            LocalDate missStart = null;

            for (LocalDate date = rangeStart; !date.isAfter(today); date = date.plusDays(1)) {
                DayOfWeek dayOfWeek = date.getDayOfWeek();
                if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
                    continue;
                }
                if (attendedDates.contains(date)) {
                    consecutiveMiss = 0;
                    missStart = null;
                } else {
                    if (missStart == null) {
                        missStart = date;
                    }
                    consecutiveMiss++;
                    if (consecutiveMiss >= ABNORMAL_CONSECUTIVE_DAYS) {
                        Map<String, Object> info = new HashMap<>();
                        info.put("empId", emp.getId());
                        info.put("empName", emp.getName());
                        info.put("empNo", emp.getEmpNo());
                        info.put("missStartDate", missStart);
                        info.put("missEndDate", date);
                        info.put("consecutiveDays", consecutiveMiss);
                        info.put("status", "连续缺勤");
                        result.add(info);
                        break;
                    }
                }
            }
        }

        return result;
    }

    @Override
    public long countTodayAttendance() {
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getAttendDate, today)
               .isNotNull(Attendance::getCheckInTime);
        return this.count(wrapper);
    }
}