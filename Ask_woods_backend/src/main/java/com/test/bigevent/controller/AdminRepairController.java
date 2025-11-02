package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.pojo.entity.RepairFeedback;
import com.test.bigevent.service.RepairFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理员报修管理控制器
 */
@RestController
@RequestMapping("/api/admin/repair")
public class AdminRepairController {

    @Autowired
    private RepairFeedbackService repairFeedbackService;
    @Autowired
    private com.test.bigevent.service.AuditLogService auditLogService;

    /**
     * 获取所有报修申请列表
     */
    @GetMapping("/feedbacks")
    public Result<Page<RepairFeedback>> getAllRepairFeedbacks(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "deviceType", required = false) String deviceType,
            @RequestParam(value = "urgencyLevel", required = false) String urgencyLevel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        try {
            // 验证管理员权限
            if (!isAdmin()) {
                return Result.error("权限不足，需要管理员权限");
            }

            Pageable pageable = PageRequest.of(page, size);
            Page<RepairFeedback> feedbacks = repairFeedbackService.getAllRepairFeedbacks(status, deviceType, urgencyLevel, pageable);

            return Result.success(feedbacks);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取报修列表失败：" + e.getMessage());
        }
    }

    /**
     * 更新报修申请状态
     */
    @PutMapping("/feedback/{feedbackId}/status")
    public Result<RepairFeedback> updateRepairStatus(
            @PathVariable Long feedbackId,
            @RequestParam("status") Integer status) {

        try {
            // 验证管理员权限
            if (!isAdmin()) {
                return Result.error("权限不足，需要管理员权限");
            }

            // 验证状态值
            if (status < 1 || status > 4) {
                return Result.error("无效的状态值，状态值应为1-4");
            }

            RepairFeedback feedback = repairFeedbackService.updateRepairStatus(feedbackId, status);
            if (feedback != null) {
                // 写审计日志
                String operatorId = extractUserId();
                auditLogService.record(operatorId, "UPDATE_REPAIR_STATUS", "RepairFeedback", String.valueOf(feedbackId), "status="+status);
                return Result.success(feedback);
            } else {
                return Result.error("报修记录不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新状态失败：" + e.getMessage());
        }
    }

    /**
     * 获取报修统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getRepairStatistics() {
        try {
            // 验证管理员权限
            if (!isAdmin()) {
                return Result.error("权限不足，需要管理员权限");
            }

            List<RepairFeedback> allFeedbacks = repairFeedbackService.getAllRepairFeedbacks(null, null, null, Pageable.unpaged()).getContent();

            // 统计各状态的数量
            long pendingCount = allFeedbacks.stream().filter(f -> f.getStatus() == 1).count();
            long processingCount = allFeedbacks.stream().filter(f -> f.getStatus() == 2).count();
            long resolvedCount = allFeedbacks.stream().filter(f -> f.getStatus() == 3).count();
            long closedCount = allFeedbacks.stream().filter(f -> f.getStatus() == 4).count();

            // 统计各设备类型的数量
            long elevatorCount = allFeedbacks.stream().filter(f -> "elevator".equals(f.getDeviceType())).count();
            long lightingCount = allFeedbacks.stream().filter(f -> "lighting".equals(f.getDeviceType())).count();
            long waterCount = allFeedbacks.stream().filter(f -> "water".equals(f.getDeviceType())).count();
            long powerCount = allFeedbacks.stream().filter(f -> "power".equals(f.getDeviceType())).count();
            long doorCount = allFeedbacks.stream().filter(f -> "door".equals(f.getDeviceType())).count();
            long otherCount = allFeedbacks.stream().filter(f -> "other".equals(f.getDeviceType())).count();

            // 统计各紧急程度的数量
            long generalCount = allFeedbacks.stream().filter(f -> "general".equals(f.getUrgencyLevel())).count();
            long urgentCount = allFeedbacks.stream().filter(f -> "urgent".equals(f.getUrgencyLevel())).count();
            long immediateCount = allFeedbacks.stream().filter(f -> "immediate".equals(f.getUrgencyLevel())).count();

            Map<String, Object> statistics = Map.of(
                    "totalCount", allFeedbacks.size(),
                    "statusCounts", Map.of(
                            "pending", pendingCount,
                            "processing", processingCount,
                            "resolved", resolvedCount,
                            "closed", closedCount
                    ),
                    "deviceTypeCounts", Map.of(
                            "elevator", elevatorCount,
                            "lighting", lightingCount,
                            "water", waterCount,
                            "power", powerCount,
                            "door", doorCount,
                            "other", otherCount
                    ),
                    "urgencyLevelCounts", Map.of(
                            "general", generalCount,
                            "urgent", urgentCount,
                            "immediate", immediateCount
                    )
            );

            return Result.success(statistics);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取统计信息失败：" + e.getMessage());
        }
    }

    /**
     * 验证是否为管理员
     */
    private boolean isAdmin() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            // 检查用户是否具有 "ROLE_ADMIN" 权限
            boolean hasAdminRole = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));
            
            if (hasAdminRole) {
                return true;
            }

            // 向下兼容旧的 "isSuperAdmin" 逻辑
            Object principal = authentication.getPrincipal();
            if (principal instanceof Map) {
                Map<String, Object> claims = (Map<String, Object>) principal;
                Object isAdminObj = claims.get("isSuperAdmin");
                // 检查isSuperAdmin是否为true，或者不为false（即null或true）
                return !Boolean.FALSE.equals(isAdminObj);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private String extractUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Object principal = authentication.getPrincipal();
            if (principal instanceof Map) {
                Map<?, ?> claims = (Map<?, ?>) principal;
                Object userIdObj = claims.get("userId");
                return userIdObj != null ? userIdObj.toString() : null;
            }
        } catch (Exception ignored) {}
        return null;
    }
}
