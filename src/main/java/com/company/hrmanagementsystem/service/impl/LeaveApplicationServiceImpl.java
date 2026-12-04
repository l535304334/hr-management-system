package com.company.hrmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.hrmanagementsystem.entity.LeaveApplication;
import com.company.hrmanagementsystem.mapper.LeaveApplicationMapper;
import com.company.hrmanagementsystem.service.LeaveApplicationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class LeaveApplicationServiceImpl extends ServiceImpl<LeaveApplicationMapper, LeaveApplication> implements LeaveApplicationService {

    @Override
    public Page<LeaveApplication> getPageList(Integer page, Integer size, Long empId, Byte status) {
        Page<LeaveApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();
        if (empId != null) {
            wrapper.eq(LeaveApplication::getEmpId, empId);
        }
        if (status != null) {
            wrapper.eq(LeaveApplication::getStatus, status);
        }
        wrapper.orderByDesc(LeaveApplication::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    @Override
    public Page<LeaveApplication> getPendingList(Integer page, Integer size) {
        Page<LeaveApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaveApplication::getStatus, (byte) 0);
        wrapper.orderByDesc(LeaveApplication::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    @Override
    public boolean submitApplication(LeaveApplication leaveApplication) {
        leaveApplication.setStatus((byte) 0);
        long days = ChronoUnit.DAYS.between(leaveApplication.getStartDate(), leaveApplication.getEndDate()) + 1;
        leaveApplication.setDays((int) days);
        leaveApplication.setCreateTime(LocalDateTime.now());
        leaveApplication.setUpdateTime(LocalDateTime.now());
        return this.save(leaveApplication);
    }

    @Override
    public boolean approveApplication(Long id, Long approverId, Byte status, String approveRemark) {
        LeaveApplication leaveApplication = this.getById(id);
        if (leaveApplication == null) {
            return false;
        }
        if (leaveApplication.getStatus() != 0) {
            return false;
        }
        if (status != 1 && status != 2) {
            return false;
        }
        leaveApplication.setApproverId(approverId);
        leaveApplication.setStatus(status);
        leaveApplication.setApproveRemark(approveRemark);
        leaveApplication.setApproveTime(LocalDateTime.now());
        leaveApplication.setUpdateTime(LocalDateTime.now());
        return this.updateById(leaveApplication);
    }

    @Override
    public long countPendingApplications() {
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaveApplication::getStatus, (byte) 0);
        return this.count(wrapper);
    }
}