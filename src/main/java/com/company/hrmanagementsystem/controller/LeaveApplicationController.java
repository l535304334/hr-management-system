package com.company.hrmanagementsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.common.Permission;
import com.company.hrmanagementsystem.common.RequiresPermission;
import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.LeaveApplication;
import com.company.hrmanagementsystem.service.LeaveApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/leave-application")
public class LeaveApplicationController {

    @Autowired
    private LeaveApplicationService leaveApplicationService;

    @GetMapping("/list")
    public Result<Page<LeaveApplication>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long empId,
            @RequestParam(required = false) Byte status) {
        Page<LeaveApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();
        if (empId != null) {
            wrapper.eq(LeaveApplication::getEmpId, empId);
        }
        if (status != null) {
            wrapper.eq(LeaveApplication::getStatus, status);
        }
        wrapper.orderByDesc(LeaveApplication::getCreateTime);
        Page<LeaveApplication> result = leaveApplicationService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<LeaveApplication> getById(@PathVariable Long id) {
        LeaveApplication leaveApplication = leaveApplicationService.getById(id);
        if (leaveApplication == null) {
            return Result.error("请假申请不存在");
        }
        return Result.success(leaveApplication);
    }

    @RequiresPermission(Permission.LEAVE_SUBMIT)
    @PostMapping
    public Result<String> submit(@RequestBody LeaveApplication leaveApplication) {
        leaveApplication.setStatus((byte) 0);
        long days = ChronoUnit.DAYS.between(leaveApplication.getStartDate(), leaveApplication.getEndDate()) + 1;
        leaveApplication.setDays((int) days);
        leaveApplication.setCreateTime(LocalDateTime.now());
        leaveApplication.setUpdateTime(LocalDateTime.now());
        boolean success = leaveApplicationService.save(leaveApplication);
        if (success) {
            return Result.success("请假申请提交成功");
        }
        return Result.error("请假申请提交失败");
    }

    @RequiresPermission(Permission.LEAVE_APPROVE)
    @PutMapping("/{id}/approve")
    public Result<String> approve(
            @PathVariable Long id,
            @RequestParam Long approverId,
            @RequestParam Byte status,
            @RequestParam(required = false) String approveRemark) {
        LeaveApplication leaveApplication = leaveApplicationService.getById(id);
        if (leaveApplication == null) {
            return Result.error("请假申请不存在");
        }
        if (leaveApplication.getStatus() != 0) {
            return Result.error("该申请已审批，请勿重复操作");
        }
        if (status != 1 && status != 2) {
            return Result.error("审批状态无效，只能为1(通过)或2(拒绝)");
        }
        leaveApplication.setApproverId(approverId);
        leaveApplication.setStatus(status);
        leaveApplication.setApproveRemark(approveRemark);
        leaveApplication.setApproveTime(LocalDateTime.now());
        leaveApplication.setUpdateTime(LocalDateTime.now());
        boolean success = leaveApplicationService.updateById(leaveApplication);
        if (success) {
            return Result.success("审批操作成功");
        }
        return Result.error("审批操作失败");
    }

    @GetMapping("/pending")
    public Result<Page<LeaveApplication>> pending(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<LeaveApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaveApplication::getStatus, (byte) 0);
        wrapper.orderByDesc(LeaveApplication::getCreateTime);
        Page<LeaveApplication> result = leaveApplicationService.page(pageParam, wrapper);
        return Result.success(result);
    }
}
