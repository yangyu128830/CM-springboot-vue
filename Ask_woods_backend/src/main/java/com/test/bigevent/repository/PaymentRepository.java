package com.test.bigevent.repository;

import com.test.bigevent.pojo.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Date;
import java.math.BigDecimal;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // 基础查询方法
    List<Payment> findByUserId(String userId);
    List<Payment> findByStatus(String status);
    List<Payment> findByCategory(String category);
    List<Payment> findByUserIdAndStatus(String userId, String status);

    // 地址相关查询
    @Query("SELECT p FROM Payment p WHERE p.addressUnit = :unit")
    List<Payment> findByAddressUnit(@Param("unit") String unit);

    @Query("SELECT p FROM Payment p WHERE p.addressBuilding = :building")
    List<Payment> findByAddressBuilding(@Param("building") String building);

    @Query("SELECT p FROM Payment p WHERE p.addressUnit = :unit AND p.addressBuilding = :building")
    List<Payment> findByAddressUnitAndBuilding(@Param("unit") String unit, @Param("building") String building);

    @Query("SELECT p FROM Payment p WHERE p.addressUnit = :unit AND p.addressBuilding = :building AND p.addressFloor = :floor")
    List<Payment> findByAddressUnitBuildingFloor(@Param("unit") String unit, @Param("building") String building, @Param("floor") String floor);

    // 分页查询
    Page<Payment> findAll(Pageable pageable);
    Page<Payment> findByUserId(String userId, Pageable pageable);
    Page<Payment> findByStatus(String status, Pageable pageable);
    Page<Payment> findByCategory(String category, Pageable pageable);

    // 逾期查询
    @Query("SELECT p FROM Payment p WHERE p.dueDate < :currentDate AND p.status = 'pending'")
    List<Payment> findOverduePayments(@Param("currentDate") Date currentDate);

    // 统计查询
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") String status);

    // 按类别统计
    @Query("SELECT p.category, COUNT(p), SUM(p.amount) FROM Payment p GROUP BY p.category")
    List<Object[]> getCategoryStatistics();

    // 按用户统计
    @Query("SELECT p.userId, p.username, COUNT(p), SUM(p.amount) FROM Payment p GROUP BY p.userId, p.username")
    List<Object[]> getUserStatistics();

    // 搜索功能
    @Query("SELECT p FROM Payment p WHERE LOWER(p.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR p.paymentId LIKE CONCAT('%', :keyword, '%')")
    List<Payment> searchByKeyword(@Param("keyword") String keyword);

    // 高级搜索（带分页）
    @Query("SELECT p FROM Payment p WHERE " +
           "(:userId IS NULL OR p.userId = :userId) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:category IS NULL OR p.category = :category) AND " +
           "(:unit IS NULL OR p.addressUnit = :unit) AND " +
           "(:building IS NULL OR p.addressBuilding = :building) AND " +
           "(:floor IS NULL OR p.addressFloor = :floor) AND " +
           "(:room IS NULL OR p.addressRoom = :room) AND " +
           "(:keyword IS NULL OR LOWER(p.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Payment> findByFilters(@Param("userId") String userId,
                               @Param("status") String status,
                               @Param("category") String category,
                               @Param("unit") String unit,
                               @Param("building") String building,
                               @Param("floor") String floor,
                               @Param("room") String room,
                               @Param("keyword") String keyword,
                               Pageable pageable);

    // 排序查询
    @Query("SELECT p FROM Payment p WHERE p.userId = :userId ORDER BY p.createdAt DESC")
    List<Payment> findByUserIdOrderByCreatedAtDesc(@Param("userId") String userId);

    @Query("SELECT p FROM Payment p ORDER BY p.createdAt DESC")
    List<Payment> findAllOrderByCreatedAtDesc();

    @Query("SELECT p FROM Payment p ORDER BY p.amount DESC")
    List<Payment> findAllOrderByAmountDesc();

    // 批量更新状态
    @Query("UPDATE Payment p SET p.status = :newStatus, p.updatedAt = CURRENT_TIMESTAMP WHERE p.id IN :ids")
    int updateStatusByIds(@Param("ids") List<Long> ids, @Param("newStatus") String newStatus);

    // 批量删除
    @Query("DELETE FROM Payment p WHERE p.id IN :ids")
    int deleteByIds(@Param("ids") List<Long> ids);

    // 按日期范围查询
    @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate")
    List<Payment> findByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    // 按缴费日期查询
    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate")
    List<Payment> findByPaymentDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    // 获取最新的费用记录
    @Query("SELECT p FROM Payment p ORDER BY p.createdAt DESC")
    List<Payment> findLatestPayments(Pageable pageable);

    // ============ 用户端专用查询方法 ============

    // 按用户ID和状态排序查询
    @Query("SELECT p FROM Payment p WHERE p.userId = :userId AND p.status = :status ORDER BY p.createdAt DESC")
    List<Payment> findByUserIdAndStatusOrderByCreatedAtDesc(@Param("userId") String userId, @Param("status") String status);

    // 按用户ID和创建时间范围查询（用于本月查询）
    @Query("SELECT p FROM Payment p WHERE p.userId = :userId AND p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Payment> findByUserIdAndCreatedAtBetween(@Param("userId") String userId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    // 按用户ID分页查询（用于最近记录）
    @Query("SELECT p FROM Payment p WHERE p.userId = :userId ORDER BY p.createdAt DESC")
    List<Payment> findByUserIdOrderByCreatedAtDesc(@Param("userId") String userId, Pageable pageable);
}
