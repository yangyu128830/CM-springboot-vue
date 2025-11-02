package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.pojo.entity.ProblemFeedback;
import com.test.bigevent.repository.ProblemFeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/problem")
public class AdminProblemController {

    @Autowired
    private ProblemFeedbackRepository repository;

    @GetMapping("/feedbacks")
    public Result<List<ProblemFeedback>> list(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "problemType", required = false) String problemType) {
        if (!isAdmin()) return Result.error("权限不足，需要管理员权限");
        List<ProblemFeedback> list = repository.findAll();
        if (status != null) list = list.stream().filter(x -> x.getStatus() != null && x.getStatus().equals(status)).toList();
        if (problemType != null && !problemType.isEmpty()) list = list.stream().filter(x -> problemType.equals(x.getProblemType())).toList();
        return Result.success(list);
    }

    @PutMapping("/feedback/{id}/status")
    public Result<ProblemFeedback> updateStatus(@PathVariable("id") Long id, @RequestParam("status") Integer status) {
        if (!isAdmin()) return Result.error("权限不足，需要管理员权限");
        return repository.findById(id)
                .map(x -> {
                    x.setStatus(status);
                    repository.save(x);
                    return Result.success(x);
                })
                .orElse(Result.error("反馈不存在"));
    }

    private boolean isAdmin() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Object principal = authentication.getPrincipal();
            System.out.println("AdminProblemController - Principal: " + principal);
            
            if (principal instanceof Map) {
                Map<?, ?> claims = (Map<?, ?>) principal;
                Object isAdminObj = claims.get("isSuperAdmin");
                System.out.println("AdminProblemController - isSuperAdmin from claims: " + isAdminObj);
                
                // 更严格的检查：确保是Boolean类型且为true
                if (isAdminObj instanceof Boolean) {
                    return Boolean.TRUE.equals(isAdminObj);
                } else if (isAdminObj instanceof String) {
                    return "true".equalsIgnoreCase((String) isAdminObj);
                }
            }
        } catch (Exception e) {
            System.err.println("AdminProblemController - Error checking admin status: " + e.getMessage());
        }
        return false;
    }
}


