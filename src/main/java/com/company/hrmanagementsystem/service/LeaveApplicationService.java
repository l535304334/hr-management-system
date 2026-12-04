package com.company.hrmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.company.hrmanagementsystem.entity.LeaveApplication;

public interface LeaveApplicationService extends IService<LeaveApplication> {

    Page<LeaveApplication> getPageList(Integer page, Integer size, Long empId, Byte status);

    Page<LeaveApplication> getPendingList(Integer page, Integer size);

    boolean submitApplication(LeaveApplication leaveApplication);

    boolean approveApplication(Long id, Long approverId, Byte status, String approveRemark);

    /**
     * 统计待审批请假申请数量
     */
    long countPendingApplications();
}