package com.test.bigevent.pojo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "users")
public class User {
    /**
     * 用户主键
     */
    @Id
    @Column(name = "user_id")
    private String userId;

    /**
     * 用户是创建日期
     */
    @Column(name = "create_at")
    private java.sql.Timestamp createAt;

    /**
     * 用户账号
     */
    @Column(name = "username")
    private String username;

    /**
     * 密码密文
     */
    @Column(name = "password")
    private String password;

    /**
     * 用户电子邮件地址
     */
    @Column(name = "email")
    private String email;

    /**
     * 用户昵称
     */
    @Column(name = "nickname")
    private String nickname;

    /**
     * 用户头像资源
     */
    @Column(name = "avatar")
    private String avatar;

    /**
     * 用户手机号码
     */
    @Column(name = "phone")
    private String phone;

    /**
     * 用户地址
     */
    @Column(name = "address")
    private String address;

    /**
     * 是否是平台超级管理员
     */
    @Column(name = "is_super_admin")
    private Boolean isSuperAdmin;

    /**
     * 用户性别
     * 0 女 1 男 2 保密
     */
    @Column(name = "sex")
    private Integer sex;

    @Column(name = "created_at")
    private java.sql.Timestamp createdAt;

    @Column(name = "updated_at")
    private java.sql.Timestamp updatedAt;
}
