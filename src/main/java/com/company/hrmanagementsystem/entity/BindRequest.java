package com.company.hrmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("bind_request")
public class BindRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long employeeId;
    private Long userId;
    private Byte status;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Long requestBy;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Long approveBy;
    private LocalDateTime createTime;
    private LocalDateTime approveTime;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String employeeName;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String username;
}
