package com.company.hrmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 请假申请表
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Getter
@Setter
@TableName("leave_application")
public class LeaveApplication implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 请假ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 员工ID
     */
    @TableField("emp_id")
    private Long empId;

    /**
     * 请假类型：1-事假，2-病假，3-年假，4-婚假，5-产假
     */
    @TableField("leave_type")
    private Byte leaveType;

    /**
     * 开始日期
     */
    @TableField("start_date")
    private LocalDate startDate;

    /**
     * 结束日期
     */
    @TableField("end_date")
    private LocalDate endDate;

    /**
     * 请假天数
     */
    @TableField("days")
    private Integer days;

    /**
     * 请假原因
     */
    @TableField("reason")
    private String reason;

    /**
     * 状态：0-待审批，1-已通过，2-已拒绝
     */
    @TableField("status")
    private Byte status;

    /**
     * 审批人ID
     */
    @TableField("approver_id")
    private Long approverId;

    /**
     * 审批时间
     */
    @TableField("approve_time")
    private LocalDateTime approveTime;

    /**
     * 审批备注
     */
    @TableField("approve_remark")
    private String approveRemark;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
}
