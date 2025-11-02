package com.test.bigevent.service;

import com.test.bigevent.pojo.entity.Payment;
import com.test.bigevent.pojo.dto.Result;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Date;

public interface PaymentService {

    // ============ 基础CRUD操作 ============

    /**
     * 创建费用记录
     */
    Payment createPayment(Payment payment);

    /**
     * 根据ID查询费用
     */
    Payment findById(Long id);

    /**
     * 根据用户ID查询费用列表
     */
    List<Payment> findByUserId(String userId);

    /**
     * 根据用户ID和状态查询费用列表
     */
    List<Payment> findByUserIdAndStatus(String userId, String status);

    /**
     * 查询所有费用
     */
    List<Payment> findAll();

    /**
     * 根据状态查询费用
     */
    List<Payment> findByStatus(String status);

    /**
     * 根据类别查询费用
     */
    List<Payment> findByCategory(String category);

    /**
     * 更新费用状态
     */
    Payment updatePaymentStatus(Long id, String status, String paymentMethod);

    /**
     * 更新费用信息
     */
    Payment updatePayment(Payment payment);

    /**
     * 删除费用
     */
    void deletePayment(Long id);

    /**
     * 批量创建费用
     */
    List<Payment> batchCreatePayments(List<Payment> payments);

    // ============ 分页查询 ============

    /**
     * 分页查询所有费用
     */
    Page<Payment> findAll(Pageable pageable);

    /**
     * 根据用户ID分页查询费用
     */
    Page<Payment> findByUserId(String userId, Pageable pageable);

    /**
     * 根据状态分页查询费用
     */
    Page<Payment> findByStatus(String status, Pageable pageable);

    /**
     * 根据类别分页查询费用
     */
    Page<Payment> findByCategory(String category, Pageable pageable);

    // ============ 地址查询 ============

    /**
     * 根据单元查询费用
     */
    List<Payment> findByAddressUnit(String unit);

    /**
     * 根据栋查询费用
     */
    List<Payment> findByAddressBuilding(String building);

    /**
     * 根据单元和栋查询费用
     */
    List<Payment> findByAddressUnitAndBuilding(String unit, String building);

    /**
     * 根据完整地址查询费用
     */
    List<Payment> findByAddressUnitBuildingFloor(String unit, String building, String floor);

    // ============ 高级查询 ============

    /**
     * 高级筛选查询（带分页）
     */
    Page<Payment> findByFilters(String userId, String status, String category,
                               String unit, String building, String floor, String room,
                               String keyword, Pageable pageable);

    /**
     * 搜索功能
     */
    List<Payment> searchByKeyword(String keyword);

    /**
     * 按日期范围查询
     */
    List<Payment> findByDateRange(Date startDate, Date endDate);

    /**
     * 按缴费日期范围查询
     */
    List<Payment> findByPaymentDateRange(Date startDate, Date endDate);

    /**
     * 获取最新的费用记录
     */
    List<Payment> findLatestPayments(int limit);

    // ============ 统计功能 ============

    /**
     * 获取费用统计信息
     */
    Map<String, Object> getPaymentStatistics();

    /**
     * 获取逾期费用
     */
    List<Payment> findOverduePayments();

    /**
     * 获取类别统计
     */
    List<Map<String, Object>> getCategoryStatistics();

    /**
     * 获取用户统计
     */
    List<Map<String, Object>> getUserStatistics();

    // ============ 批量操作 ============

    /**
     * 批量更新状态
     */
    int batchUpdateStatus(List<Long> ids, String status);

    /**
     * 批量删除
     */
    int batchDelete(List<Long> ids);

    // ============ 工具方法 ============

    /**
     * 生成费用编号
     */
    String generatePaymentId();

    /**
     * 格式化地址显示
     */
    String formatAddress(Payment payment);

    // ============ 用户端专用方法 ============

    /**
     * 根据用户ID查询逾期费用
     */
    List<Payment> findOverduePaymentsByUserId(String userId);

    /**
     * 获取用户缴费统计信息
     */
    Map<String, Object> getUserPaymentStatistics(String userId);

    /**
     * 获取用户本月的缴费记录
     */
    List<Payment> findCurrentMonthPaymentsByUserId(String userId);

    /**
     * 获取用户最近的缴费记录
     */
    List<Payment> findRecentPaymentsByUserId(String userId, int limit);

    /**
     * 批量更新用户指定账单状态
     */
    int batchUpdateStatusByUserId(List<Long> ids, String status, String paymentMethod, String userId);
}
