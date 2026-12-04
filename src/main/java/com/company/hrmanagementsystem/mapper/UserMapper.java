package com.company.hrmanagementsystem.mapper;

import com.company.hrmanagementsystem.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 系统用户表 Mapper 接口
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}
