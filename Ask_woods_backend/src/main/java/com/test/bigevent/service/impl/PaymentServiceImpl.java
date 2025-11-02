package com.test.bigevent.service.impl;

import com.test.bigevent.pojo.entity.Payment;
import com.test.bigevent.repository.PaymentRepository;
import com.test.bigevent.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    @Transactional
    public Payment createPayment(Payment payment) {
        if (payment.getPaymentId() == null || payment.getPaymentId().isEmpty()) {
            payment.setPaymentId(generatePaymentId());
        }
        payment.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        payment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return paymentRepository.save(payment);
    }

    @Override
    public Payment findById(Long id) {
        return paymentRepository.findById(id).orElse(null);
    }

    @Override
    public List<Payment> findByUserId(String userId) {
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<Payment> findByUserIdAndStatus(String userId, String status) {
        return paymentRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status);
    }

    @Override
    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    @Override
    public List<Payment> findByStatus(String status) {
        return paymentRepository.findByStatus(status);
    }

    @Override
    public List<Payment> findByCategory(String category) {
        return paymentRepository.findByCategory(category);
    }

    @Override
    @Transactional
    public Payment updatePaymentStatus(Long id, String status, String paymentMethod) {
        Payment payment = paymentRepository.findById(id).orElse(null);
        if (payment != null) {
            payment.setStatus(status);
            if ("paid".equals(status) && payment.getPaymentDate() == null) {
                payment.setPaymentDate(new Timestamp(System.currentTimeMillis()));
                payment.setPaymentMethod(paymentMethod);
            }
            payment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            return paymentRepository.save(payment);
        }
        return null;
    }

    @Override
    @Transactional
    public Payment updatePayment(Payment payment) {
        Payment existing = paymentRepository.findById(payment.getId()).orElse(null);
        if (existing != null) {
            payment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            return paymentRepository.save(payment);
        }
        return null;
    }

    @Override
    @Transactional
    public void deletePayment(Long id) {
        paymentRepository.deleteById(id);
    }

    @Override
    @Transactional
    public List<Payment> batchCreatePayments(List<Payment> payments) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        payments.forEach(payment -> {
            if (payment.getPaymentId() == null || payment.getPaymentId().isEmpty()) {
                payment.setPaymentId(generatePaymentId());
            }
            payment.setCreatedAt(now);
            payment.setUpdatedAt(now);
        });
        return paymentRepository.saveAll(payments);
    }

    @Override
    public Map<String, Object> getPaymentStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 状态统计
        long pendingCount = paymentRepository.countByStatus("pending");
        long paidCount = paymentRepository.countByStatus("paid");
        long overdueCount = paymentRepository.countByStatus("overdue");

        // 金额统计
        BigDecimal pendingAmount = paymentRepository.sumAmountByStatus("pending");
        BigDecimal paidAmount = paymentRepository.sumAmountByStatus("paid");
        BigDecimal overdueAmount = paymentRepository.sumAmountByStatus("overdue");

        // 处理null值
        pendingAmount = pendingAmount != null ? pendingAmount : BigDecimal.ZERO;
        paidAmount = paidAmount != null ? paidAmount : BigDecimal.ZERO;
        overdueAmount = overdueAmount != null ? overdueAmount : BigDecimal.ZERO;

        stats.put("pendingCount", pendingCount);
        stats.put("paidCount", paidCount);
        stats.put("overdueCount", overdueCount);
        stats.put("pendingAmount", pendingAmount);
        stats.put("paidAmount", paidAmount);
        stats.put("overdueAmount", overdueAmount);
        stats.put("totalAmount", pendingAmount.add(paidAmount).add(overdueAmount));

        return stats;
    }

    @Override
    public List<Payment> findOverduePayments() {
        return paymentRepository.findOverduePayments(new Date());
    }

    @Override
    public String generatePaymentId() {
        return "PAY" + System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
    }

    // ============ 分页查询实现 ============

    @Override
    public Page<Payment> findAll(Pageable pageable) {
        return paymentRepository.findAll(pageable);
    }

    @Override
    public Page<Payment> findByUserId(String userId, Pageable pageable) {
        return paymentRepository.findByUserId(userId, pageable);
    }

    @Override
    public Page<Payment> findByStatus(String status, Pageable pageable) {
        return paymentRepository.findByStatus(status, pageable);
    }

    @Override
    public Page<Payment> findByCategory(String category, Pageable pageable) {
        return paymentRepository.findByCategory(category, pageable);
    }

    // ============ 地址查询实现 ============

    @Override
    public List<Payment> findByAddressUnit(String unit) {
        return paymentRepository.findByAddressUnit(unit);
    }

    @Override
    public List<Payment> findByAddressBuilding(String building) {
        return paymentRepository.findByAddressBuilding(building);
    }

    @Override
    public List<Payment> findByAddressUnitAndBuilding(String unit, String building) {
        return paymentRepository.findByAddressUnitAndBuilding(unit, building);
    }

    @Override
    public List<Payment> findByAddressUnitBuildingFloor(String unit, String building, String floor) {
        return paymentRepository.findByAddressUnitBuildingFloor(unit, building, floor);
    }

    // ============ 高级查询实现 ============

    @Override
    public Page<Payment> findByFilters(String userId, String status, String category,
                                     String unit, String building, String floor, String room,
                                     String keyword, Pageable pageable) {
        return paymentRepository.findByFilters(userId, status, category, unit, building, floor, room, keyword, pageable);
    }

    @Override
    public List<Payment> searchByKeyword(String keyword) {
        return paymentRepository.searchByKeyword(keyword);
    }

    @Override
    public List<Payment> findByDateRange(Date startDate, Date endDate) {
        return paymentRepository.findByDateRange(startDate, endDate);
    }

    @Override
    public List<Payment> findByPaymentDateRange(Date startDate, Date endDate) {
        return paymentRepository.findByPaymentDateRange(startDate, endDate);
    }

    @Override
    public List<Payment> findLatestPayments(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return paymentRepository.findLatestPayments(pageable);
    }

    // ============ 统计功能实现 ============

    @Override
    public List<Map<String, Object>> getCategoryStatistics() {
        List<Object[]> results = paymentRepository.getCategoryStatistics();
        return results.stream().map(row -> {
            Map<String, Object> map = new HashMap<>();
            map.put("category", row[0]);
            map.put("count", row[1]);
            map.put("totalAmount", row[2]);
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getUserStatistics() {
        List<Object[]> results = paymentRepository.getUserStatistics();
        return results.stream().map(row -> {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", row[0]);
            map.put("username", row[1]);
            map.put("count", row[2]);
            map.put("totalAmount", row[3]);
            return map;
        }).collect(Collectors.toList());
    }

    // ============ 批量操作实现 ============

    @Override
    @Transactional
    public int batchUpdateStatus(List<Long> ids, String status) {
        return paymentRepository.updateStatusByIds(ids, status);
    }

    @Override
    @Transactional
    public int batchDelete(List<Long> ids) {
        return paymentRepository.deleteByIds(ids);
    }

    // ============ 工具方法实现 ============

    @Override
    public String formatAddress(Payment payment) {
        if (payment == null) {
            return "未填写";
        }

        List<String> addressParts = new ArrayList<>();
        if (payment.getAddressUnit() != null && !payment.getAddressUnit().isEmpty()) {
            addressParts.add(payment.getAddressUnit() + "单元");
        }
        if (payment.getAddressBuilding() != null && !payment.getAddressBuilding().isEmpty()) {
            addressParts.add(payment.getAddressBuilding() + "栋");
        }
        if (payment.getAddressFloor() != null && !payment.getAddressFloor().isEmpty()) {
            addressParts.add(payment.getAddressFloor() + "楼");
        }
        if (payment.getAddressRoom() != null && !payment.getAddressRoom().isEmpty()) {
            addressParts.add(payment.getAddressRoom() + "号");
        }

        return addressParts.isEmpty() ? "未填写" : String.join(" ", addressParts);
    }

    // ============ 用户端专用方法实现 ============

    @Override
    public List<Payment> findOverduePaymentsByUserId(String userId) {
        List<Payment> userPayments = paymentRepository.findByUserIdAndStatus(userId, "pending");
        Date now = new Date();
        return userPayments.stream()
            .filter(payment -> payment.getDueDate() != null && payment.getDueDate().before(now))
            .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getUserPaymentStatistics(String userId) {
        List<Payment> userPayments = paymentRepository.findByUserId(userId);

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalBills", userPayments.size());

        long pendingCount = userPayments.stream()
            .filter(payment -> "pending".equals(payment.getStatus()))
            .count();
        statistics.put("pendingCount", pendingCount);

        long paidCount = userPayments.stream()
            .filter(payment -> "paid".equals(payment.getStatus()))
            .count();
        statistics.put("paidCount", paidCount);

        long overdueCount = userPayments.stream()
            .filter(payment -> "pending".equals(payment.getStatus()) &&
                     payment.getDueDate() != null &&
                     payment.getDueDate().before(new Date()))
            .count();
        statistics.put("overdueCount", overdueCount);

        BigDecimal totalAmount = userPayments.stream()
            .filter(payment -> "pending".equals(payment.getStatus()))
            .map(payment -> payment.getAmount() != null ? payment.getAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.put("totalPendingAmount", totalAmount);

        BigDecimal totalPaidAmount = userPayments.stream()
            .filter(payment -> "paid".equals(payment.getStatus()))
            .map(payment -> payment.getAmount() != null ? payment.getAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.put("totalPaidAmount", totalPaidAmount);

        return statistics;
    }

    @Override
    public List<Payment> findCurrentMonthPaymentsByUserId(String userId) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startOfMonth = cal.getTime();

        cal.add(Calendar.MONTH, 1);
        Date startOfNextMonth = cal.getTime();

        return paymentRepository.findByUserIdAndCreatedAtBetween(userId, startOfMonth, startOfNextMonth);
    }

    @Override
    public List<Payment> findRecentPaymentsByUserId(String userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Override
    @Transactional
    public int batchUpdateStatusByUserId(List<Long> ids, String status, String paymentMethod, String userId) {
        // 首先验证所有ID都属于指定用户
        List<Payment> payments = paymentRepository.findAllById(ids);
        for (Payment payment : payments) {
            if (!userId.equals(payment.getUserId())) {
                throw new IllegalArgumentException("无权限操作用户ID为 " + payment.getUserId() + " 的账单");
            }
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());
        List<Payment> paymentsToUpdate = payments.stream()
            .peek(payment -> {
                payment.setStatus(status);
                payment.setUpdatedAt(now);
                if ("paid".equals(status) && payment.getPaymentDate() == null) {
                    payment.setPaymentDate(now);
                    payment.setPaymentMethod(paymentMethod);
                }
            })
            .collect(Collectors.toList());

        paymentRepository.saveAll(paymentsToUpdate);
        return paymentsToUpdate.size();
    }
}
