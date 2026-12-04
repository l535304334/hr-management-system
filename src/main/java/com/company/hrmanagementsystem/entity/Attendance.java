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
 * 考勤记录表
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Getter
@Setter
@TableName("attendance")
public class Attendance implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 考勤ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 员工ID
     */
    @TableField("emp_id")
    private Long empId;

    /**
     * 考勤日期
     */
    @TableField("attend_date")
    private LocalDate attendDate;

    /**
     * 签到时间
     */
    @TableField("check_in_time")
    private LocalDateTime checkInTime;

    /**
     * 签退时间
     */
    @TableField("check_out_time")
    private LocalDateTime checkOutTime;

    /**
     * 状态：1-正常，2-迟到，3-早退，4-缺勤
     */
    @TableField("status")
    private Byte status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
