package com.company.hrmanagementsystem.controller;

import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.Role;
import com.company.hrmanagementsystem.entity.UserRole;
import com.company.hrmanagementsystem.service.UserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user-role")
public class UserRoleController {

    @Autowired
    private UserRoleService userRoleService;

    @PostMapping("/assign")
    public Result<Void> assignRole(@RequestBody UserRole userRole) {
        if (userRole.getUserId() == null || userRole.getRoleId() == null) {
            return Result.error("用户ID和角色ID不能为空");
        }
        boolean success = userRoleService.assignRole(userRole.getUserId(), userRole.getRoleId());
        if (!success) {
            return Result.error("该用户已拥有此角色");
        }
        return Result.success();
    }

    @DeleteMapping("/{userId}/{roleId}")
    public Result<Void> removeRole(@PathVariable Long userId, @PathVariable Long roleId) {
        boolean success = userRoleService.removeRole(userId, roleId);
        if (!success) {
            return Result.error("删除用户角色失败");
        }
        return Result.success();
    }

    @GetMapping("/{userId}")
    public Result<List<Role>> getUserRoles(@PathVariable Long userId) {
        List<Role> roles = userRoleService.getRolesByUserId(userId);
        return Result.success(roles);
    }
}
