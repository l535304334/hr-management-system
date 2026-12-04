package com.company.hrmanagementsystem.service.impl;

import com.company.hrmanagementsystem.entity.Role;
import com.company.hrmanagementsystem.mapper.RoleMapper;
import com.company.hrmanagementsystem.service.RoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 角色表 服务实现类
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Override
    public Role getRoleById(Long id) {
        return this.getById(id);
    }

    @Override
    public boolean addRole(Role role) {
        return this.save(role);
    }

    @Override
    public boolean updateRole(Role role) {
        return this.updateById(role);
    }

    @Override
    public boolean deleteRole(Long id) {
        return this.removeById(id);
    }
}
