package com.company.hrmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 薪资记录表
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Getter
@Setter
@TableName("salary")
public class Salary implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 薪资ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 员工ID
     */
    @TableField("emp_id")
    private Long empId;

    /**
     * 薪资月份（格式：2024-05）
     */
    @TableField("salary_month")
    private String salaryMonth;

    /**
     * 基本工资
     */
    @TableField("basic_salary")
    private BigDecimal basicSalary;

    /**
     * 奖金
     */
    @TableField("bonus")
    private BigDecimal bonus;

    /**
     * 扣款
     */
    @TableField("deduction")
    private BigDecimal deduction;

    /**
     * 实发工资
     */
    @TableField("net_salary")
    private BigDecimal netSalary;

    /**
     * 发放日期
     */
    @TableField("pay_time")
    private LocalDate payTime;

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
