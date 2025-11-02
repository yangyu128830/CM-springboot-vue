package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.ProblemFeedbackDTO;
import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.pojo.entity.ProblemFeedback;
import com.test.bigevent.service.ProblemFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/problem")
public class ProblemFeedbackController {

    @Autowired
    private ProblemFeedbackService problemFeedbackService;

    @PostMapping("/feedback")
    public Result<ProblemFeedback> submitFeedback(
            @ModelAttribute ProblemFeedbackDTO dto,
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

                    // 提交反馈
                    ProblemFeedback feedback = problemFeedbackService.submitFeedback(userId, dto, images);
                    return Result.success(feedback);
                }
            }

            return Result.error("未登录或token无效");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("提交失败：" + e.getMessage());
        }
    }

    @GetMapping("/feedbacks")
    public Result<List<ProblemFeedback>> getUserFeedbacks() {
        try {
            // 从JWT token中获取用户ID
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Object principal = authentication.getPrincipal();

            if (principal instanceof Map) {
                Map<String, Object> claims = (Map<String, Object>) principal;
                Object userIdObj = claims.get("userId");

                if (userIdObj != null) {
                    String userId = userIdObj.toString();
                    List<ProblemFeedback> feedbacks = problemFeedbackService.getUserFeedbacks(userId);
                    return Result.success(feedbacks);
                }
            }

            return Result.error("未登录或token无效");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取反馈列表失败：" + e.getMessage());
        }
    }

    @PutMapping("/feedback/{feedbackId}/cancel")
    public Result<?> cancelFeedback(@PathVariable Long feedbackId) {
        try {
            // 从JWT token中获取用户ID
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Object principal = authentication.getPrincipal();

            if (principal instanceof Map) {
                Map<String, Object> claims = (Map<String, Object>) principal;
                Object userIdObj = claims.get("userId");

                if (userIdObj != null) {
                    String userId = userIdObj.toString();
                    boolean success = problemFeedbackService.cancelFeedback(feedbackId, userId);
                    if (success) {
                        return Result.success("反馈已取消");
                    } else {
                        return Result.error("取消失败：反馈不存在或无权限");
                    }
                }
            }

            return Result.error("未登录或token无效");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("取消反馈失败：" + e.getMessage());
        }
    }
} 