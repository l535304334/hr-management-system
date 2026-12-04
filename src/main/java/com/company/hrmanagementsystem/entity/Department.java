package com.company.hrmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 部门表
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Getter
@Setter
@TableName("department")
public class Department implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 部门ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 部门名称
     */
    @TableField("dept_name")
    private String deptName;

    /**
     * 上级部门ID（0表示顶级部门）
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 部门负责人ID（关联员工表）
     */
    @TableField("manager_id")
    private Long managerId;

    /**
     * 部门电话
     */
    @TableField("phone")
    private String phone;

    /**
     * 部门地址
     */
    @TableField("address")
    private String address;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
