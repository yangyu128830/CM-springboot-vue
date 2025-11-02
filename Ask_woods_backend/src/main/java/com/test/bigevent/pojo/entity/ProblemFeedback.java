package com.test.bigevent.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "problem_feedback")
public class ProblemFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feedback_id")
    private Long feedbackId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "problem_type")
    private String problemType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "contact_person")
    private String contactPerson;

    @Column(name = "contact_info")
    private String contactInfo;

    @Column(name = "image_urls")
    private String imageUrls; // 存储多个图片URL，用逗号分隔

    @Column(name = "status")
    private Integer status; // 1-待处理, 2-处理中, 3-已解决

    @Column(name = "created_at")
    private Timestamp createdAt;

    @Column(name = "updated_at")
    private Timestamp updatedAt;
} 