package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.pojo.entity.User;
import com.test.bigevent.repository.UserRepository;
import com.test.bigevent.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.sql.Timestamp;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private com.test.bigevent.service.AuditLogService auditLogService;

    @GetMapping
    public Result<List<User>> listUsers() {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        return Result.success(userRepository.findAll());
    }

    @PutMapping("/{userId}/superadmin")
    public Result<User> setSuperAdmin(@PathVariable String userId, @RequestParam("enable") boolean enable) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        return userRepository.findById(userId)
                .map(u -> {
                    u.setIsSuperAdmin(enable);
                    userRepository.save(u);
                    auditLogService.record(extractUserId(), enable ? "GRANT_SUPERADMIN" : "REVOKE_SUPERADMIN", "User", u.getUserId(), "");
                    return Result.success(u);
                })
                .orElse(Result.error("用户不存在"));
    }

    @PutMapping("/{userId}")
    public Result<User> updateUser(@PathVariable String userId, @RequestBody User patch) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        return userRepository.findById(userId)
                .map(u -> {
                    if (patch.getUsername() != null) u.setUsername(patch.getUsername());
                    if (patch.getNickname() != null) u.setNickname(patch.getNickname());
                    if (patch.getEmail() != null) u.setEmail(patch.getEmail());
                    if (patch.getPhone() != null) u.setPhone(patch.getPhone());
                    if (patch.getAvatar() != null) u.setAvatar(patch.getAvatar());
                    if (patch.getSex() != null) u.setSex(patch.getSex());
                    if (patch.getIsSuperAdmin() != null) u.setIsSuperAdmin(patch.getIsSuperAdmin());
                    u.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                    userRepository.save(u);
                    auditLogService.record(extractUserId(), "ADMIN_UPDATE_USER", "User", u.getUserId(), "");
                    return Result.success(u);
                })
                .orElse(Result.error("用户不存在"));
    }

    @PutMapping("/{userId}/password")
    public Result<String> resetPassword(@PathVariable String userId, @RequestBody Map<String, String> body) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        String newPassword = body != null ? body.get("newPassword") : null;
        if (newPassword == null || newPassword.length() < 5 || newPassword.length() > 32) {
            return Result.error("新密码长度需在5-32位之间");
        }
        return userRepository.findById(userId)
                .map(u -> {
                    u.setPassword(Md5Util.getMD5String(newPassword));
                    u.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                    userRepository.save(u);
                    auditLogService.record(extractUserId(), "ADMIN_RESET_PASSWORD", "User", u.getUserId(), "");
                    return Result.success("密码已重置");
                })
                .orElse(Result.error("用户不存在"));
    }

    private boolean isAdmin() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            System.out.println("=== 权限检查调试 ===");
            System.out.println("Authentication: " + authentication);
            
            if (authentication == null) {
                System.out.println("Authentication 为 null");
                return false;
            }
            
            Object principal = authentication.getPrincipal();
            System.out.println("Principal: " + principal);
            System.out.println("Principal类型: " + (principal != null ? principal.getClass().getName() : "null"));
            
            if (principal instanceof Map) {
                Map<?, ?> claims = (Map<?, ?>) principal;
                System.out.println("Claims Map: " + claims);
                
                Object isAdminObj = claims.get("isSuperAdmin");
                System.out.println("isSuperAdmin值: " + isAdminObj);
                System.out.println("isSuperAdmin类型: " + (isAdminObj != null ? isAdminObj.getClass().getName() : "null"));
                
                // 增强的权限检查逻辑，处理不同类型的值
                boolean result = false;
                if (isAdminObj != null) {
                    if (isAdminObj instanceof Boolean) {
                        result = (Boolean) isAdminObj;
                    } else if (isAdminObj instanceof String) {
                        result = Boolean.parseBoolean((String) isAdminObj);
                    } else if (isAdminObj instanceof Number) {
                        result = ((Number) isAdminObj).intValue() != 0;
                    } else {
                        result = Boolean.TRUE.equals(isAdminObj);
                    }
                }

                // 数据库兜底：如果token里不是管理员（或为null），尝试根据userId到数据库再核验一遍
                if (!result) {
                    Object userIdObj = claims.get("userId");
                    String userId = userIdObj != null ? userIdObj.toString() : null;
                    System.out.println("兜底校验 - userId: " + userId);
                    if (userId != null) {
                        try {
                            java.util.Optional<User> dbUserOpt = userRepository.findById(userId);
                            if (dbUserOpt.isPresent()) {
                                User dbUser = dbUserOpt.get();
                                Boolean dbAdmin = dbUser.getIsSuperAdmin();
                                System.out.println("兜底校验 - DB isSuperAdmin: " + dbAdmin);
                                if (Boolean.TRUE.equals(dbAdmin)) {
                                    result = true;
                                }
                            } else {
                                System.out.println("兜底校验 - 数据库不存在该用户");
                            }
                        } catch (Exception ex) {
                            System.err.println("兜底校验异常: " + ex.getMessage());
                        }
                    }
                }

                System.out.println("权限检查结果: " + result);
                return result;
            } else {
                System.out.println("Principal 不是 Map 类型");
            }
        } catch (Exception e) {
            System.err.println("权限检查异常: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    private String extractUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                System.out.println("extractUserId: Authentication 为 null");
                return null;
            }
            
            Object principal = authentication.getPrincipal();
            System.out.println("extractUserId - Principal: " + principal);
            
            if (principal instanceof Map) {
                Map<?, ?> claims = (Map<?, ?>) principal;
                Object userIdObj = claims.get("userId");
                System.out.println("extractUserId - userId: " + userIdObj);
                return userIdObj != null ? userIdObj.toString() : null;
            }
        } catch (Exception e) {
            System.err.println("extractUserId异常: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}


