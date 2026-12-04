package com.company.hrmanagementsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 员工基本信息表 Mapper 接口
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {

    Page<Employee> selectEmployeePage(Page<Employee> page, @Param("name") String name, @Param("phone") String phone, @Param("deptId") Long deptId);
}
