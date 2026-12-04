package com.company.hrmanagementsystem.controller;

import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.Role;
import com.company.hrmanagementsystem.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @GetMapping("/list")
    public Result<List<Role>> list() {
        List<Role> list = roleService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Role> getById(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }

    @PostMapping
    public Result<Role> add(@RequestBody Role role) {
        boolean success = roleService.addRole(role);
        if (!success) {
            return Result.error("添加角色失败");
        }
        return Result.success(role);
    }

    @PutMapping
    public Result<Role> update(@RequestBody Role role) {
        if (role.getId() == null) {
            return Result.error("角色ID不能为空");
        }
        Role existingRole = roleService.getRoleById(role.getId());
        if (existingRole == null) {
            return Result.error("角色不存在");
        }
        boolean success = roleService.updateRole(role);
        if (!success) {
            return Result.error("更新角色失败");
        }
        return Result.success(role);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        roleService.deleteRole(id);
        return Result.success();
    }
}
