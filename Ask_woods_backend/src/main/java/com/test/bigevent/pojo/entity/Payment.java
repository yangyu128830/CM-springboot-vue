package com.test.bigevent.pojo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@Table(name = "payments")
public class Payment {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 费用编号
     */
    @Column(name = "payment_id")
    private String paymentId;

    /**
     * 用户ID
     */
    @Column(name = "user_id")
    private String userId;

    /**
     * 用户名
     */
    @Column(name = "username")
    private String username;

    /**
     * 地址信息 - 单元
     */
    @Column(name = "address_unit")
    private String addressUnit;

    /**
     * 地址信息 - 栋
     */
    @Column(name = "address_building")
    private String addressBuilding;

    /**
     * 地址信息 - 楼
     */
    @Column(name = "address_floor")
    private String addressFloor;

    /**
     * 地址信息 - 房间号
     */
    @Column(name = "address_room")
    private String addressRoom;

    /**
     * 费用类别
     */
    @Column(name = "category")
    private String category;

    /**
     * 费用金额
     */
    @Column(name = "amount")
    private BigDecimal amount;

    /**
     * 状态
     */
    @Column(name = "status")
    private String status;

    /**
     * 应缴日期
     */
    @Column(name = "due_date")
    private Date dueDate;

    /**
     * 实际缴费日期
     */
    @Column(name = "payment_date")
    private java.sql.Timestamp paymentDate;

    /**
     * 费用说明
     */
    @Column(name = "description")
    private String description;

    /**
     * 支付方式
     */
    @Column(name = "payment_method")
    private String paymentMethod;

    /**
     * 发票号码
     */
    @Column(name = "invoice_number")
    private String invoiceNumber;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private java.sql.Timestamp createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private java.sql.Timestamp updatedAt;
}
