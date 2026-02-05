package com.xmy.studentwork.common.util;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtils {

    // TODO: 生产环境应放入配置文件
    private static final byte[] KEY = "StudentWork_Hardcore_Secret_2026".getBytes();

    public String createToken(Long userId, String username, String role) {
        Map<String, Object> payload = new HashMap<>();
        payload.put(JWTPayload.ISSUED_AT, DateUtil.date());
        payload.put(JWTPayload.EXPIRES_AT, DateUtil.date().offset(DateField.HOUR, 24)); // 24小时过期
        payload.put("id", userId);
        payload.put("username", username);
        payload.put("role", role);
        return JWTUtil.createToken(payload, KEY);
    }

    public boolean verify(String token) {
        try {
            return JWTUtil.verify(token, KEY);
        } catch (Exception e) {
            return false;
        }
    }

    public Long getUserId(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            return Long.valueOf(jwt.getPayload("id").toString());
        } catch (Exception e) {
            return null;
        }
    }

    public String getRole(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            return jwt.getPayload("role").toString();
        } catch (Exception e) {
            return null;
        }
    }

    public String getUsername(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            return jwt.getPayload("username").toString();
        } catch (Exception e) {
            return null;
        }
    }
}
