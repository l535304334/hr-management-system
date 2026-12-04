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
 * 员工基本信息表
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Getter
@Setter
@TableName("employee")
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 员工工号
     */
    @TableField("emp_no")
    private String empNo;

    /**
     * 姓名
     */
    @TableField("name")
    private String name;

    /**
     * 性别：男/女
     */
    @TableField("gender")
    private String gender;

    /**
     * 出生日期
     */
    @TableField("birthday")
    private LocalDate birthday;

    /**
     * 身份证号
     */
    @TableField("id_card")
    private String idCard;

    /**
     * 手机号码
     */
    @TableField("phone")
    private String phone;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 家庭住址
     */
    @TableField("address")
    private String address;

    /**
     * 所属部门ID
     */
    @TableField("dept_id")
    private Long deptId;

    /**
     * 职位
     */
    @TableField("position")
    private String position;

    /**
     * 入职日期
     */
    @TableField("entry_date")
    private LocalDate entryDate;

    /**
     * 离职日期
     */
    @TableField("leave_date")
    private LocalDate leaveDate;

    /**
     * 状态：1-在职，0-离职
     */
    @TableField("status")
    private Byte status;

    /**
     * 关联系统用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 所属部门名称（非数据库字段）
     */
    @TableField(exist = false)
    private String deptName;

    /**
     * 绑定的系统用户名（非数据库字段）
     */
    @TableField(exist = false)
    private String username;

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
