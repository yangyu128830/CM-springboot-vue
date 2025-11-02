package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.pojo.entity.AuditLog;
import com.test.bigevent.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/audit")
public class AuditLogController {

    @Autowired
    private AuditLogRepository repository;

    @GetMapping
    public Result<List<AuditLog>> list() {
        if (!isAdmin()) return Result.error("权限不足，需要管理员权限");
        return Result.success(repository.findAll());
    }

    private boolean isAdmin() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Object principal = authentication.getPrincipal();
            if (principal instanceof Map) {
                Map<?, ?> claims = (Map<?, ?>) principal;
                Object isAdminObj = claims.get("isSuperAdmin");
                return isAdminObj != null && Boolean.TRUE.equals(isAdminObj);
            }
        } catch (Exception ignored) { }
        return false;
    }
}


