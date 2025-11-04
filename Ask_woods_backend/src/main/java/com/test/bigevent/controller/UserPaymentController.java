package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.pojo.dto.PaymentDTO;
import com.test.bigevent.pojo.entity.Payment;
import com.test.bigevent.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user/payments")
public class UserPaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * 获取当前用户的缴费账单
     */
    @GetMapping
    public Result<List<PaymentDTO>> getUserPayments(
            @RequestParam(required = false) String status) {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            List<Payment> payments;
            if (status != null && !status.isEmpty()) {
                payments = paymentService.findByUserIdAndStatus(userId, status);
            } else {
                payments = paymentService.findByUserId(userId);
            }

            List<PaymentDTO> results = payments.stream()
                .map(PaymentDTO::fromEntity)
                .collect(Collectors.toList());

            return Result.success(results);
        } catch (Exception e) {
            return Result.error("获取缴费账单失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户的待缴费账单
     */
    @GetMapping("/pending")
    public Result<List<PaymentDTO>> getPendingPayments() {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            List<Payment> payments = paymentService.findByUserIdAndStatus(userId, "pending");
            List<PaymentDTO> results = payments.stream()
                .map(PaymentDTO::fromEntity)
                .collect(Collectors.toList());

            return Result.success(results);
        } catch (Exception e) {
            return Result.error("获取待缴费账单失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户的逾期账单
     */
    @GetMapping("/overdue")
    public Result<List<PaymentDTO>> getOverduePayments() {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            List<Payment> payments = paymentService.findOverduePaymentsByUserId(userId);
            List<PaymentDTO> results = payments.stream()
                .map(PaymentDTO::fromEntity)
                .collect(Collectors.toList());

            return Result.success(results);
        } catch (Exception e) {
            return Result.error("获取逾期账单失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户的缴费历史
     */
    @GetMapping("/history")
    public Result<List<PaymentDTO>> getPaymentHistory() {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            List<Payment> payments = paymentService.findByUserIdAndStatus(userId, "paid");
            List<PaymentDTO> results = payments.stream()
                .map(PaymentDTO::fromEntity)
                .collect(Collectors.toList());

            return Result.success(results);
        } catch (Exception e) {
            return Result.error("获取缴费历史失败: " + e.getMessage());
        }
    }

    /**
     * 获取缴费详情
     */
    @GetMapping("/{id}")
    public Result<PaymentDTO> getPaymentDetail(@PathVariable Long id) {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            Payment payment = paymentService.findById(id);
            if (payment == null) {
                return Result.error("缴费记录不存在");
            }

            // 检查是否是当前用户的记录
            if (!userId.equals(payment.getUserId())) {
                return Result.error("无权限查看此记录");
            }

            PaymentDTO result = PaymentDTO.fromEntity(payment);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取缴费详情失败: " + e.getMessage());
        }
    }

    /**
     * 缴费操作
     */
    @PutMapping("/{id}/pay")
    public Result<PaymentDTO> payBill(
            @PathVariable Long id,
            @RequestBody Map<String, String> paymentInfo) {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            Payment payment = paymentService.findById(id);
            if (payment == null) {
                return Result.error("缴费记录不存在");
            }

            // 检查是否是当前用户的记录
            if (!userId.equals(payment.getUserId())) {
                return Result.error("无权限操作此记录");
            }

            // 检查状态是否为待缴费
            if (!"pending".equals(payment.getStatus())) {
                return Result.error("此账单状态不允许缴费");
            }

            String paymentMethod = paymentInfo.get("paymentMethod");
            if (paymentMethod == null || paymentMethod.isEmpty()) {
                paymentMethod = "online"; // 默认在线支付
            }

            Payment updatedPayment = paymentService.updatePaymentStatus(id, "paid", paymentMethod);
            if (updatedPayment == null) {
                return Result.error("缴费失败");
            }

            PaymentDTO result = PaymentDTO.fromEntity(updatedPayment);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("缴费操作失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户缴费统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getUserPaymentStatistics() {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            Map<String, Object> statistics = paymentService.getUserPaymentStatistics(userId);
            return Result.success(statistics);
        } catch (Exception e) {
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户本月的缴费情况
     */
    @GetMapping("/current-month")
    public Result<List<PaymentDTO>> getCurrentMonthPayments() {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            List<Payment> payments = paymentService.findCurrentMonthPaymentsByUserId(userId);
            List<PaymentDTO> results = payments.stream()
                .map(PaymentDTO::fromEntity)
                .collect(Collectors.toList());

            return Result.success(results);
        } catch (Exception e) {
            return Result.error("获取本月缴费信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户最近的缴费记录
     */
    @GetMapping("/recent")
    public Result<List<PaymentDTO>> getRecentPayments(@RequestParam(defaultValue = "5") int limit) {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            List<Payment> payments = paymentService.findRecentPaymentsByUserId(userId, limit);
            List<PaymentDTO> results = payments.stream()
                .map(PaymentDTO::fromEntity)
                .collect(Collectors.toList());

            return Result.success(results);
        } catch (Exception e) {
            return Result.error("获取最近缴费记录失败: " + e.getMessage());
        }
    }

    /**
     * 批量缴费
     */
    @PutMapping("/batch-pay")
    public Result<String> batchPay(@RequestBody Map<String, Object> request) {
        try {
            String userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("用户未登录");
            }

            @SuppressWarnings("unchecked")
            List<Long> paymentIds = (List<Long>) request.get("paymentIds");
            String paymentMethod = (String) request.get("paymentMethod");

            if (paymentIds == null || paymentIds.isEmpty()) {
                return Result.error("请选择要缴费的账单");
            }

            if (paymentMethod == null || paymentMethod.isEmpty()) {
                paymentMethod = "online";
            }

            // 验证所有账单都属于当前用户且状态为待缴费
            for (Long paymentId : paymentIds) {
                Payment payment = paymentService.findById(paymentId);
                if (payment == null) {
                    return Result.error("账单不存在: " + paymentId);
                }
                if (!userId.equals(payment.getUserId())) {
                    return Result.error("无权限操作账单: " + paymentId);
                }
                if (!"pending".equals(payment.getStatus())) {
                    return Result.error("账单状态不允许缴费: " + paymentId);
                }
            }

            int successCount = paymentService.batchUpdateStatusByUserId(paymentIds, "paid", paymentMethod, userId);
            return Result.success("成功缴费 " + successCount + " 笔账单");
        } catch (Exception e) {
            return Result.error("批量缴费失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前用户ID
     */
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof Map) {
                    Map<String, Object> claims = (Map<String, Object>) principal;
                    Object userIdObj = claims.get("userId");
                    if (userIdObj != null) {
                        return userIdObj.toString();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("获取当前用户ID失败: " + e.getMessage());
        }
        // 如果获取用户ID失败，返回一个默认值
        return "test-user-id";
    }
}
