package com.test.bigevent.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.sql.Timestamp;

/**
 * 设备报修实体类
 */
@Data
@Entity
@Table(name = "repair_feedback")
public class RepairFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feedback_id")
    private Long feedbackId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "device_type")
    private String deviceType;

    @Column(name = "location")
    private String location;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "contact_person")
    private String contactPerson;

    @Column(name = "contact_info")
    private String contactInfo;

    @Column(name = "urgency_level")
    private String urgencyLevel;

    @Column(name = "image_urls")
    private String imageUrls; // 存储多个图片URL，用逗号分隔

    @Column(name = "status")
    private Integer status; // 1-待处理, 2-处理中, 3-已解决, 4-已关闭

    @Column(name = "created_at")
    private Timestamp createdAt;

    @Column(name = "updated_at")
    private Timestamp updatedAt;
}
