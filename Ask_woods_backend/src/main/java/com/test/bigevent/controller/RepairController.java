package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.RepairFeedbackDTO;
import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.pojo.entity.RepairFeedback;
import com.test.bigevent.service.RepairFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 设备报修控制器 - 使用repair_feedback表
 */
@RestController
@RequestMapping("/api/repair")
public class RepairController {

    @Autowired
    private RepairFeedbackService repairFeedbackService;

    /**
     * 提交设备报修申请
     */
    @PostMapping("/feedback")
    public Result<RepairFeedback> submitRepairFeedback(
            @ModelAttribute RepairFeedbackDTO dto,
            @RequestParam(value = "images", required = false) List<MultipartFile> images) {

        try {
            // 从JWT token中获取用户ID
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Object principal = authentication.getPrincipal();

            if (principal instanceof Map) {
                Map<String, Object> claims = (Map<String, Object>) principal;
                Object userIdObj = claims.get("userId");

                if (userIdObj != null) {
                    String userId = userIdObj.toString();

                    // 提交报修申请
                    RepairFeedback feedback = repairFeedbackService.submitRepairFeedback(userId, dto, images);
                    return Result.success(feedback);
                }
            }

            return Result.error("未登录或token无效");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("提交失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户的报修记录列表
     */
    @GetMapping("/feedbacks")
    public Result<List<RepairFeedback>> getUserRepairFeedbacks() {
        try {
            // 从JWT token中获取用户ID
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Object principal = authentication.getPrincipal();

            if (principal instanceof Map) {
                Map<String, Object> claims = (Map<String, Object>) principal;
                Object userIdObj = claims.get("userId");

                if (userIdObj != null) {
                    String userId = userIdObj.toString();
                    List<RepairFeedback> feedbacks = repairFeedbackService.getUserRepairFeedbacks(userId);
                    return Result.success(feedbacks);
                }
            }

            return Result.error("未登录或token无效");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取报修记录失败：" + e.getMessage());
        }
    }

    /**
     * 获取报修详情
     */
    @GetMapping("/feedback/{feedbackId}")
    public Result<RepairFeedback> getRepairFeedbackDetail(@PathVariable Long feedbackId) {
        try {
            RepairFeedback feedback = repairFeedbackService.getRepairFeedbackById(feedbackId);
            if (feedback != null) {
                return Result.success(feedback);
            } else {
                return Result.error("报修记录不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取报修详情失败：" + e.getMessage());
        }
    }

    /**
     * 取消设备报修申请
     */
    @PutMapping("/feedback/{feedbackId}/cancel")
    public Result<?> cancelRepairFeedback(@PathVariable Long feedbackId) {
        try {
            // 从JWT token中获取用户ID
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Object principal = authentication.getPrincipal();

            if (principal instanceof Map) {
                Map<String, Object> claims = (Map<String, Object>) principal;
                Object userIdObj = claims.get("userId");

                if (userIdObj != null) {
                    String userId = userIdObj.toString();
                    boolean success = repairFeedbackService.cancelRepairFeedback(feedbackId, userId);
                    if (success) {
                        return Result.success("报修申请已取消");
                    } else {
                        return Result.error("取消失败：报修申请不存在或无权限");
                    }
                }
            }

            return Result.error("未登录或token无效");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("取消报修申请失败：" + e.getMessage());
        }
    }
}
