package com.company.hrmanagementsystem.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 本地开发调试端点。
 * 仅在 dev profile 下注册，避免在生产环境暴露口令哈希比对/生成能力。
 */
@Profile("dev")
@RestController
@RequestMapping("/test")
public class TestController {

    private final PasswordEncoder passwordEncoder;

    public TestController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/password-check")
    public Map<String, Object> checkPassword(@RequestParam String rawPassword, @RequestParam String encodedPassword) {
        Map<String, Object> result = new HashMap<>();
        result.put("matches", passwordEncoder.matches(rawPassword, encodedPassword));
        result.put("rawPassword", rawPassword);
        result.put("encodedPassword", encodedPassword);
        result.put("newEncoded", passwordEncoder.encode(rawPassword));
        return result;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> result = new HashMap<>();
        result.put("status", "UP");
        result.put("message", "HR Management System is running");
        return result;
    }
}