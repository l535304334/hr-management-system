package com.company.hrmanagementsystem.service.impl;

import com.company.hrmanagementsystem.common.JwtUtil;
import com.company.hrmanagementsystem.common.LoginRequest;
import com.company.hrmanagementsystem.common.LoginResponse;
import com.company.hrmanagementsystem.entity.Role;
import com.company.hrmanagementsystem.entity.User;
import com.company.hrmanagementsystem.mapper.UserMapper;
import com.company.hrmanagementsystem.service.TokenBlacklistService;
import com.company.hrmanagementsystem.service.UserRoleService;
import com.company.hrmanagementsystem.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;
    private final UserRoleService userRoleService;
    private final TokenBlacklistService tokenBlacklistService;

    public UserServiceImpl(AuthenticationManager authenticationManager,
                           JwtUtil jwtUtil,
                           UserMapper userMapper,
                           UserRoleService userRoleService,
                           TokenBlacklistService tokenBlacklistService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
        this.userRoleService = userRoleService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // 获取用户角色列表
        List<String> roles = getUserRoles(request.getUsername());

        // 生成access token（包含角色信息）
        String token = jwtUtil.generateToken(request.getUsername(), roles);

        // 生成refresh token
        String refreshToken = jwtUtil.generateRefreshToken(request.getUsername());

        // 查询用户信息
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(wrapper);

        // 计算token有效期（秒）
        long expiresIn = jwtUtil.getTokenRemainingTime(token) / 1000;

        return LoginResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .roles(roles)
                .expiresIn(expiresIn)
                .build();
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        // 验证refresh token
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("无效的refresh token");
        }

        // 获取用户名
        String username = jwtUtil.getUsernameFromToken(refreshToken);

        // 获取用户角色列表
        List<String> roles = getUserRoles(username);

        // 生成新的access token
        String newToken = jwtUtil.generateToken(username, roles);

        // 生成新的refresh token（滚动更新）
        String newRefreshToken = jwtUtil.generateRefreshToken(username);

        // 查询用户信息
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);

        // 计算token有效期（秒）
        long expiresIn = jwtUtil.getTokenRemainingTime(newToken) / 1000;

        return LoginResponse.builder()
                .token(newToken)
                .refreshToken(newRefreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .roles(roles)
                .expiresIn(expiresIn)
                .build();
    }

    @Override
    public void logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 获取token剩余有效期
        long remainingTime = jwtUtil.getTokenRemainingTime(token);
        
        // 将token加入黑名单
        tokenBlacklistService.addToBlacklist(token, System.currentTimeMillis() + remainingTime);
    }

    @Override
    public List<String> getUserRoles(String username) {
        // 查询用户信息获取用户ID
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            return List.of();
        }

        // 查询用户角色
        List<Role> roles = userRoleService.getRolesByUserId(user.getId());
        
        // 返回角色编码列表
        return roles.stream()
                .map(Role::getRoleCode)
                .collect(Collectors.toList());
    }
}