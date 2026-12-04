package com.company.hrmanagementsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.company.hrmanagementsystem.entity.Role;
import com.company.hrmanagementsystem.entity.UserRole;

import java.util.List;

/**
 * <p>
 * 用户角色关联表 服务类
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
public interface UserRoleService extends IService<UserRole> {
    boolean assignRole(Long userId, Long roleId);
    boolean removeRole(Long userId, Long roleId);
    List<Role> getRolesByUserId(Long userId);
}
