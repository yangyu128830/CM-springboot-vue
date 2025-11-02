package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.ActivityParticipantDTO;
import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.service.ActivityParticipantService;
import com.test.bigevent.mapper.ActivityParticipantMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/participants")
public class ActivityParticipantController {

    @Autowired
    private ActivityParticipantService participantService;

    @Autowired
    private ActivityParticipantMapper activityParticipantMapper;

    @PostMapping("/enroll")
    public Result<?> enrollActivity(@RequestBody ActivityParticipantDTO dto) {
        System.out.println("=== 报名接口开始处理 ===");
        System.out.println("前端发送的DTO: activityId=" + dto.getActivityId() + ", userId=" + dto.getUserId());

        // 优先使用JWT中的userId，避免前端伪造或不一致
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Authentication: " + authentication);
        if (authentication != null) {
            System.out.println("Authentication principal type: " + authentication.getPrincipal().getClass());
            if (authentication.getPrincipal() instanceof Map<?, ?> map) {
                System.out.println("Principal map contents: " + map);
                Object uid = map.get("userId");
                System.out.println("JWT中的userId: " + uid);
                if (uid != null) {
                    dto.setUserId(String.valueOf(uid));
                    System.out.println("使用JWT中的userId: " + dto.getUserId());
                } else {
                    System.out.println("JWT中没有找到userId");
                }
            } else {
                System.out.println("Principal不是Map类型: " + authentication.getPrincipal());
            }
        } else {
            System.out.println("Authentication为空");
        }

        System.out.println("最终使用的userId: " + dto.getUserId());

        System.out.println("开始执行报名服务...");
        boolean success = participantService.enrollActivity(dto);
        System.out.println("报名服务结果: " + success);

        if (success) {
            System.out.println("=== 报名成功 ===");
            return Result.success();
        } else {
            System.out.println("=== 报名失败：服务返回false ===");
            return Result.error("报名失败");
        }
    }

    @PutMapping("/cancel/{activityId}/{userId}")
    public Result<?> cancelEnrollment(@PathVariable Integer activityId, @PathVariable String userId) {
        boolean success = participantService.cancelEnrollment(activityId, userId);
        return success ? Result.success() : Result.error("取消失败");
    }

    /**
     * 兼容旧前端：/api/participants/cancel/{activityId}
     * 从JWT中获取userId
     */
    @PutMapping("/cancel/{activityId}")
    public Result<?> cancelEnrollmentWithToken(@PathVariable Integer activityId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return Result.error("未登录或无效令牌");
        }
        Object principal = authentication.getPrincipal();
        String userId = null;
        if (principal instanceof Map<?, ?> map) {
            Object uid = map.get("userId");
            if (uid != null) {
                userId = String.valueOf(uid);
            }
        }
        if (userId == null || userId.isEmpty()) {
            return Result.error("无法从令牌解析userId");
        }
        boolean success = participantService.cancelEnrollment(activityId, userId);
        return success ? Result.success() : Result.error("取消失败");
    }

    @PutMapping("/confirm/{activityId}/{userId}")
    public Result<?> confirmParticipant(@PathVariable Integer activityId, @PathVariable String userId) {
        boolean success = participantService.confirmParticipant(activityId, userId);
        return success ? Result.success() : Result.error("确认失败");
    }

    /**
     * 检查某用户是否已报名某活动（只读）
     * 为兼容前端现有逻辑，返回 { code:0, msg:"已报名|未报名" }
     */
    @GetMapping("/check/{activityId}/{userId}")
    public java.util.Map<String, Object> checkEnrollment(@PathVariable Integer activityId, @PathVariable String userId) {
        boolean enrolled = activityParticipantMapper.isUserEnrolled(activityId, userId);
        java.util.Map<String, Object> resp = new java.util.HashMap<>();
        resp.put("code", 0);
        resp.put("msg", enrolled ? "已报名" : "未报名");
        return resp;
    }
}