package com.test.bigevent.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

public class ThreadLocalUtil {

    /**
     * 从SecurityContext中获取当前用户信息
     */
    public static Map<String, Object> get() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof Map) {
                return (Map<String, Object>) authentication.getPrincipal();
            }
        } catch (Exception e) {
            System.err.println("获取用户信息失败: " + e.getMessage());
        }
        return null;
    }
}
