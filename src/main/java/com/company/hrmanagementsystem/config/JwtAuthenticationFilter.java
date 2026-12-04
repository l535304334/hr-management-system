package com.company.hrmanagementsystem.config;

import com.company.hrmanagementsystem.common.JwtUtil;
import com.company.hrmanagementsystem.service.TokenBlacklistService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT认证过滤器
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final TokenBlacklistService tokenBlacklistService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil,
                                   UserDetailsService userDetailsService,
                                   TokenBlacklistService tokenBlacklistService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        // 放行登录和刷新token接口
        String path = request.getRequestURI();

        if (path.contains("/user/login") || path.contains("/user/refresh")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 获取请求头中的Authorization
        String authHeader = request.getHeader("Authorization");

        // 判断是否存在Bearer token
        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            try {
                // 去掉Bearer前缀
                String token = authHeader.substring(7);

                // 检查token是否在黑名单中
                if (tokenBlacklistService.isBlacklisted(token)) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"code\":401,\"message\":\"token已失效\"}");
                    return;
                }

                // 获取用户名
                String username = jwtUtil.getUsernameFromToken(token);

                // 如果用户名存在，并且当前未认证
                if (username != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {

                    // 查询用户
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // 验证token
                    if (jwtUtil.validateToken(token)) {
                        // 从token中获取角色信息
                        List<String> roles = jwtUtil.getRolesFromToken(token);

                        // 将角色转换为Spring Security的Authority
                        List<SimpleGrantedAuthority> authorities = roles.stream()
                                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                                .collect(Collectors.toList());

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails,
                                        null,
                                        authorities
                                );

                        // 存入Security上下文
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();

                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"code\":401,\"message\":\"token无效或已过期\"}");
                return;
            }
        }

        // 放行
        filterChain.doFilter(request, response);
    }
}