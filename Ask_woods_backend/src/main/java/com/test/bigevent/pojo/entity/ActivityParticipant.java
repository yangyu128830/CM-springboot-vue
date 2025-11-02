package com.test.bigevent.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "activity_participants")
public class ActivityParticipant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "activity_id", nullable = false)
    private Integer activityId;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(name = "enroll_time")
    private Date enrollTime;

    @Column(name = "status")
    private Byte status; // 0=报名中,1=已确认,2=已取消
}