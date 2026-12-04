package com.company.hrmanagementsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.hrmanagementsystem.common.Permission;
import com.company.hrmanagementsystem.common.RequiresPermission;
import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.Employee;
import com.company.hrmanagementsystem.entity.BindRequest;
import com.company.hrmanagementsystem.entity.User;
import com.company.hrmanagementsystem.mapper.UserMapper;
import com.company.hrmanagementsystem.service.BindRequestService;
import com.company.hrmanagementsystem.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    private final com.company.hrmanagementsystem.service.UserService userService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserController(com.company.hrmanagementsystem.service.UserService userService,
                          UserMapper userMapper,
                          PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public Result<com.company.hrmanagementsystem.common.LoginResponse> login(
            @RequestBody @jakarta.validation.Valid com.company.hrmanagementsystem.common.LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @PostMapping("/refresh")
    public Result<com.company.hrmanagementsystem.common.LoginResponse> refresh(
            @RequestBody java.util.Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        if (refreshToken == null || refreshToken.isEmpty()) {
            return Result.error("refreshToken不能为空");
        }
        return Result.success(userService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        userService.logout(token);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<User>> list() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(User::getId, User::getUsername, User::getName, User::getStatus);
        wrapper.eq(User::getStatus, (byte) 1);
        wrapper.orderByAsc(User::getId);
        return Result.success(userMapper.selectList(wrapper));
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().length() < 4) {
            return Result.error("密码至少4位");
        }
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.error("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus((byte) 2);
        userMapper.insert(user);
        return Result.success("注册申请已提交，请等待管理员审批");
    }

    @GetMapping("/pending")
    public Result<List<User>> pendingUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStatus, (byte) 2);
        wrapper.orderByAsc(User::getCreateTime);
        return Result.success(userMapper.selectList(wrapper));
    }

    @RequiresPermission(Permission.SYSTEM_USER_EDIT)
    @PutMapping("/{id}/approve")
    public Result<String> approveUser(@PathVariable Long id, @RequestParam Byte status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (user.getStatus() != 2) {
            return Result.error("该用户不在待审批状态");
        }
        if (status != 1 && status != 0) {
            return Result.error("审批状态无效，只能为1(通过)或0(拒绝)");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        return Result.success(status == 1 ? "审批通过" : "已拒绝");
    }
}
