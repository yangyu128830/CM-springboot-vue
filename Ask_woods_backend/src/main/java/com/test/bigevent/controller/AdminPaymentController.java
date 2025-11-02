package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.pojo.dto.PaymentDTO;
import com.test.bigevent.pojo.entity.Payment;
import com.test.bigevent.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private com.test.bigevent.service.AuditLogService auditLogService;

    @GetMapping
    public Result<List<PaymentDTO>> listPayments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String userId) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        List<Payment> payments;
        if (status != null && !status.isEmpty()) {
            payments = paymentService.findByStatus(status);
        } else if (category != null && !category.isEmpty()) {
            payments = paymentService.findByCategory(category);
        } else if (userId != null && !userId.isEmpty()) {
            payments = paymentService.findByUserId(userId);
        } else {
            payments = paymentService.findAll();
        }

        List<PaymentDTO> results = payments.stream()
            .map(PaymentDTO::fromEntity)
            .collect(java.util.stream.Collectors.toList());

        return Result.success(results);
    }

    @GetMapping("/{id}")
    public Result<PaymentDTO> getPayment(@PathVariable Long id) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        Payment payment = paymentService.findById(id);
        if (payment == null) {
            return Result.error("费用记录不存在");
        }
        PaymentDTO result = PaymentDTO.fromEntity(payment);
        return Result.success(result);
    }

    @PostMapping
    public Result<PaymentDTO> createPayment(@RequestBody PaymentDTO paymentDTO) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        try {
            Payment payment = paymentDTO.toEntity();
            Payment created = paymentService.createPayment(payment);
            PaymentDTO result = PaymentDTO.fromEntity(created);
            auditLogService.record(extractUserId(), "CREATE_PAYMENT", "Payment", created.getPaymentId(), "创建费用记录");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("创建费用记录失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<PaymentDTO> updatePayment(@PathVariable Long id, @RequestBody PaymentDTO paymentDTO) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        Payment existing = paymentService.findById(id);
        if (existing == null) {
            return Result.error("费用记录不存在");
        }

        try {
            Payment payment = paymentDTO.toEntity();
            payment.setId(id);
            Payment updated = paymentService.updatePayment(payment);
            if (updated == null) {
                return Result.error("更新费用记录失败");
            }

            PaymentDTO result = PaymentDTO.fromEntity(updated);
            auditLogService.record(extractUserId(), "UPDATE_PAYMENT", "Payment", updated.getPaymentId(), "更新费用记录");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("更新费用记录失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<PaymentDTO> updatePaymentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        String status = statusUpdate.get("status");
        String paymentMethod = statusUpdate.get("paymentMethod");

        if (status == null || status.isEmpty()) {
            return Result.error("状态不能为空");
        }

        Payment updated = paymentService.updatePaymentStatus(id, status, paymentMethod);
        if (updated == null) {
            return Result.error("费用记录不存在或更新失败");
        }

        PaymentDTO result = PaymentDTO.fromEntity(updated);
        auditLogService.record(extractUserId(), "UPDATE_PAYMENT_STATUS", "Payment", updated.getPaymentId(),
            "更新费用状态为: " + status + (paymentMethod != null ? ", 支付方式: " + paymentMethod : ""));
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<String> deletePayment(@PathVariable Long id) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        Payment payment = paymentService.findById(id);
        if (payment == null) {
            return Result.error("费用记录不存在");
        }

        paymentService.deletePayment(id);
        auditLogService.record(extractUserId(), "DELETE_PAYMENT", "Payment", payment.getPaymentId(), "删除费用记录");
        return Result.success("费用记录已删除");
    }

    @PostMapping("/batch")
    public Result<List<PaymentDTO>> batchCreatePayments(@RequestBody List<PaymentDTO> paymentDTOs) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        try {
            List<Payment> payments = paymentDTOs.stream()
                .map(PaymentDTO::toEntity)
                .collect(java.util.stream.Collectors.toList());

            List<Payment> created = paymentService.batchCreatePayments(payments);
            List<PaymentDTO> results = created.stream()
                .map(PaymentDTO::fromEntity)
                .collect(java.util.stream.Collectors.toList());

            auditLogService.record(extractUserId(), "BATCH_CREATE_PAYMENTS", "Payment", "batch", "批量创建费用记录");
            return Result.success(results);
        } catch (Exception e) {
            return Result.error("批量创建费用记录失败: " + e.getMessage());
        }
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getPaymentStatistics() {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        return Result.success(paymentService.getPaymentStatistics());
    }

    @GetMapping("/overdue")
    public Result<List<PaymentDTO>> getOverduePayments() {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        List<Payment> payments = paymentService.findOverduePayments();
        List<PaymentDTO> results = payments.stream()
            .map(PaymentDTO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
        return Result.success(results);
    }

    // ============ 分页查询接口 ============

    @GetMapping("/page")
    public Result<Map<String, Object>> getPaymentsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        Page<Payment> paymentPage = paymentService.findAll(pageable);

        List<PaymentDTO> content = paymentPage.getContent().stream()
            .map(PaymentDTO::fromEntity)
            .collect(java.util.stream.Collectors.toList());

        Map<String, Object> response = new java.util.HashMap<>();
        response.put("content", content);
        response.put("totalElements", paymentPage.getTotalElements());
        response.put("totalPages", paymentPage.getTotalPages());
        response.put("size", paymentPage.getSize());
        response.put("number", paymentPage.getNumber());
        response.put("numberOfElements", paymentPage.getNumberOfElements());
        response.put("first", paymentPage.isFirst());
        response.put("last", paymentPage.isLast());
        response.put("empty", paymentPage.isEmpty());

        return Result.success(response);
    }

    @GetMapping("/search")
    public Result<Map<String, Object>> searchPayments(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        try {
            List<Payment> results = paymentService.searchByKeyword(keyword);
            // 简单的分页实现
            int total = results.size();
            int fromIndex = Math.min(page * size, total);
            int toIndex = Math.min(fromIndex + size, total);
            List<Payment> pageContent = results.subList(fromIndex, toIndex);

            List<PaymentDTO> content = pageContent.stream()
                .map(PaymentDTO::fromEntity)
                .collect(java.util.stream.Collectors.toList());

            Map<String, Object> response = new java.util.HashMap<>();
            response.put("content", content);
            response.put("totalElements", total);
            response.put("totalPages", (int) Math.ceil((double) total / size));
            response.put("size", size);
            response.put("number", page);
            response.put("numberOfElements", content.size());
            response.put("first", page == 0);
            response.put("last", page >= (int) Math.ceil((double) total / size) - 1);

            return Result.success(response);
        } catch (Exception e) {
            return Result.error("搜索失败: " + e.getMessage());
        }
    }

    // ============ 地址查询接口 ============

    @GetMapping("/address/unit/{unit}")
    public Result<List<PaymentDTO>> getPaymentsByUnit(@PathVariable String unit) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        List<Payment> payments = paymentService.findByAddressUnit(unit);
        List<PaymentDTO> results = payments.stream()
            .map(PaymentDTO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
        return Result.success(results);
    }

    @GetMapping("/address/building/{building}")
    public Result<List<PaymentDTO>> getPaymentsByBuilding(@PathVariable String building) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        List<Payment> payments = paymentService.findByAddressBuilding(building);
        List<PaymentDTO> results = payments.stream()
            .map(PaymentDTO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
        return Result.success(results);
    }

    @GetMapping("/address/unit/{unit}/building/{building}")
    public Result<List<PaymentDTO>> getPaymentsByUnitAndBuilding(
            @PathVariable String unit,
            @PathVariable String building) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        List<Payment> payments = paymentService.findByAddressUnitAndBuilding(unit, building);
        List<PaymentDTO> results = payments.stream()
            .map(PaymentDTO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
        return Result.success(results);
    }

    // ============ 高级筛选接口 ============

    @GetMapping("/filter")
    public Result<Map<String, Object>> getPaymentsByFilter(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) String building,
            @RequestParam(required = false) String floor,
            @RequestParam(required = false) String room,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        try {
            Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

            Page<Payment> paymentPage = paymentService.findByFilters(
                userId, status, category, unit, building, floor, room, keyword, pageable);

            List<PaymentDTO> content = paymentPage.getContent().stream()
                .map(PaymentDTO::fromEntity)
                .collect(java.util.stream.Collectors.toList());

            Map<String, Object> response = new java.util.HashMap<>();
            response.put("content", content);
            response.put("totalElements", paymentPage.getTotalElements());
            response.put("totalPages", paymentPage.getTotalPages());
            response.put("size", paymentPage.getSize());
            response.put("number", paymentPage.getNumber());
            response.put("numberOfElements", paymentPage.getNumberOfElements());
            response.put("first", paymentPage.isFirst());
            response.put("last", paymentPage.isLast());
            response.put("empty", paymentPage.isEmpty());

            return Result.success(response);
        } catch (Exception e) {
            return Result.error("筛选失败: " + e.getMessage());
        }
    }

    // ============ 统计接口 ============

    @GetMapping("/statistics/category")
    public Result<List<Map<String, Object>>> getCategoryStatistics() {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        return Result.success(paymentService.getCategoryStatistics());
    }

    @GetMapping("/statistics/user")
    public Result<List<Map<String, Object>>> getUserStatistics() {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        return Result.success(paymentService.getUserStatistics());
    }

    @GetMapping("/latest/{limit}")
    public Result<List<PaymentDTO>> getLatestPayments(@PathVariable int limit) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }
        List<Payment> payments = paymentService.findLatestPayments(limit);
        List<PaymentDTO> results = payments.stream()
            .map(PaymentDTO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
        return Result.success(results);
    }

    // ============ 批量操作接口 ============

    @PutMapping("/batch/status")
    public Result<String> batchUpdateStatus(
            @RequestBody Map<String, Object> request) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            String status = (String) request.get("status");

            if (ids == null || ids.isEmpty() || status == null || status.isEmpty()) {
                return Result.error("参数不完整");
            }

            int updated = paymentService.batchUpdateStatus(ids, status);
            auditLogService.record(extractUserId(), "BATCH_UPDATE_PAYMENT_STATUS", "Payment",
                ids.toString(), "批量更新状态为: " + status + ", 影响记录数: " + updated);

            return Result.success("成功更新 " + updated + " 条记录");
        } catch (Exception e) {
            return Result.error("批量更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/batch")
    public Result<String> batchDelete(@RequestBody Map<String, Object> request) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");

            if (ids == null || ids.isEmpty()) {
                return Result.error("参数不完整");
            }

            int deleted = paymentService.batchDelete(ids);
            auditLogService.record(extractUserId(), "BATCH_DELETE_PAYMENTS", "Payment",
                ids.toString(), "批量删除记录，影响记录数: " + deleted);

            return Result.success("成功删除 " + deleted + " 条记录");
        } catch (Exception e) {
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

    // ============ 日期范围查询接口 ============

    @GetMapping("/date-range")
    public Result<List<PaymentDTO>> getPaymentsByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            java.util.Date start = sdf.parse(startDate);
            java.util.Date end = sdf.parse(endDate);

            List<Payment> payments = paymentService.findByDateRange(start, end);
            List<PaymentDTO> results = payments.stream()
                .map(PaymentDTO::fromEntity)
                .collect(java.util.stream.Collectors.toList());

            return Result.success(results);
        } catch (Exception e) {
            return Result.error("日期格式错误或查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/payment-date-range")
    public Result<List<PaymentDTO>> getPaymentsByPaymentDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        if (!isAdmin()) {
            return Result.error("权限不足，需要管理员权限");
        }

        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            java.util.Date start = sdf.parse(startDate);
            java.util.Date end = sdf.parse(endDate);

            List<Payment> payments = paymentService.findByPaymentDateRange(start, end);
            List<PaymentDTO> results = payments.stream()
                .map(PaymentDTO::fromEntity)
                .collect(java.util.stream.Collectors.toList());

            return Result.success(results);
        } catch (Exception e) {
            return Result.error("日期格式错误或查询失败: " + e.getMessage());
        }
    }

    private boolean isAdmin() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                return false;
            }

            // 从JWT claims中获取isSuperAdmin字段
            Object principal = authentication.getPrincipal();
            if (principal instanceof Map) {
                Map<String, Object> claims = (Map<String, Object>) principal;
                Object isSuperAdminObj = claims.get("isSuperAdmin");
                if (isSuperAdminObj != null) {
                    return Boolean.valueOf(isSuperAdminObj.toString());
                }
            }

            // 降级检查：尝试从authorities中查找ROLE_ADMIN
            return authentication.getAuthorities().stream()
                    .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        } catch (Exception e) {
            System.err.println("isAdmin() check failed: " + e.getMessage());
            return false;
        }
    }

    private String extractUserId() {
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
                // 降级方案：尝试使用authentication.getName()
                return authentication.getName();
            }
        } catch (Exception e) {
            System.err.println("extractUserId() failed: " + e.getMessage());
        }
        return "system";
    }
}
