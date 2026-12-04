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
 * 劳动合同表
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Getter
@Setter
@TableName("contract")
public class Contract implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 合同ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 员工ID
     */
    @TableField("emp_id")
    private Long empId;

    /**
     * 合同编号
     */
    @TableField("contract_no")
    private String contractNo;

    /**
     * 合同类型：固定期限/无固定期限
     */
    @TableField("contract_type")
    private String contractType;

    /**
     * 合同开始日期
     */
    @TableField("start_date")
    private LocalDate startDate;

    /**
     * 合同结束日期
     */
    @TableField("end_date")
    private LocalDate endDate;

    /**
     * 状态：1-有效，0-已过期
     */
    @TableField("status")
    private Byte status;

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
