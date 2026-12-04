package com.company.hrmanagementsystem.service;

import com.company.hrmanagementsystem.entity.Role;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 角色表 服务类
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
public interface RoleService extends IService<Role> {
    Role getRoleById(Long id);
    boolean addRole(Role role);
    boolean updateRole(Role role);
    boolean deleteRole(Long id);
}
